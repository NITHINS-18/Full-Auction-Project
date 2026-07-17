package com.auction.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.auction.dto.RegisterRequest;
import com.auction.dto.UserResponse;
import com.auction.dto.RegisterResponse;
import com.auction.entity.EmailVerification;
import com.auction.entity.User;
import com.auction.repository.AutoBidRepository;
import com.auction.repository.BidRepository;
import com.auction.repository.EmailVerificationRepository;
import com.auction.repository.FraudFlagRepository;
import com.auction.repository.NotificationRepository;
import com.auction.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailVerificationRepository emailVerificationRepository;

    @Autowired
    private OtpService otpService;

    @Autowired
    private FraudFlagRepository fraudFlagRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private AutoBidRepository autoBidRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Registration step 1:
     * - Validate username/email uniqueness (check both users table and pending verifications).
     * - Do NOT create a User record yet.
     * - Store all registration data in email_verification temporarily.
     * - Send OTP email.
     */
    public RegisterResponse register(RegisterRequest request) {
        // Check for existing username/email in the users table
        if (repository.existsByUsername(request.getUsername())) {
            return new RegisterResponse("Username already exists", null);
        }
        if (repository.existsByEmail(request.getEmail())) {
            return new RegisterResponse("Email already exists", null);
        }

        // Also check if there is a pending (unverified) registration for this email
        // Delete any old pending verification for this email so the user can re-register
        emailVerificationRepository.deleteByEmail(request.getEmail());

        // Encode password now so we can store it safely in the temp table
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        String requestedRole = request.getRole() != null ? request.getRole().toUpperCase() : "BUYER";
        if (!requestedRole.equals("BUYER") && !requestedRole.equals("SELLER") && !requestedRole.equals("ADMIN")) {
            requestedRole = "BUYER";
        }

        // Generate OTP
        String otp = otpService.generateOtp();

        // Store ALL registration data temporarily in email_verification — NO user record yet
        EmailVerification pending = new EmailVerification(
                request.getEmail(),
                request.getUsername(),
                encodedPassword,
                requestedRole,
                otp,
                LocalDateTime.now().plusMinutes(10)
        );
        emailVerificationRepository.save(pending);

        // Send OTP email — failure is non-fatal, OTP is still saved in DB
        try {
            otpService.sendOtpEmail(request.getEmail(), otp);
        } catch (Exception e) {
            System.err.println("WARNING: Email send failed for " + request.getEmail() + ": " + e.getMessage());
            System.out.println("=========================================");
            System.out.println("FALLBACK OTP FOR " + request.getEmail() + ": " + otp);
            System.out.println("=========================================");
        }

        return new RegisterResponse("OTP sent to your email. Please verify.", null);
    }

    /**
     * Registration step 2 (called after OTP is verified):
     * - Read the pending EmailVerification record.
     * - Create and save the real User record.
     * - Delete the temporary EmailVerification record.
     *
     * @return true if user was created successfully, false if no pending record found.
     */
    public boolean createUserAfterVerification(String email) {
        Optional<EmailVerification> opt = emailVerificationRepository.findTopByEmailOrderByCreatedAtDesc(email);
        if (opt.isEmpty()) {
            return false;
        }
        EmailVerification pending = opt.get();

        User user = new User();
        user.setUsername(pending.getUsername());
        user.setName(pending.getUsername());
        user.setEmail(pending.getEmail());
        user.setPassword(pending.getPassword()); // already BCrypt encoded
        user.setRole(pending.getRole() != null ? pending.getRole() : "BUYER");
        user.setEnabled(true); // Account is immediately active after verification

        repository.save(user);

        // Remove the temporary verification record
        emailVerificationRepository.deleteByEmail(email);

        return true;
    }

    public List<UserResponse> getAllUsers() {
        return repository.findAll().stream()
                .map(user -> new UserResponse(
                        user.getId(), user.getUsername(), user.getName(), user.getEmail(), user.getRole(),
                        user.getBudgetCap(), user.getTotalSpent(), user.getPhone(), user.getBio(), user.getAvatarUrl()
                ))
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return new UserResponse(
                user.getId(), user.getUsername(), user.getName(), user.getEmail(), user.getRole(),
                user.getBudgetCap(), user.getTotalSpent(), user.getPhone(), user.getBio(), user.getAvatarUrl()
        );
    }

    @Transactional
    public void deleteUser(Long id) {
        // 1. Delete fraud flags where this user is the suspect
        fraudFlagRepository.deleteBySuspectUserId(id);
        // 2. Delete all bids placed by this user
        bidRepository.deleteByBidderId(id);
        // 3. Delete all auto-bids placed by this user
        autoBidRepository.deleteByBidderId(id);
        // 4. Delete all notifications for this user
        notificationRepository.deleteByUserId(id);
        // 5. Now it is safe to delete the user
        repository.deleteById(id);
    }

    public UserResponse updateBudgetCap(Long id, Double budgetCap) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setBudgetCap(budgetCap);
        repository.save(user);
        return new UserResponse(
                user.getId(), user.getUsername(), user.getName(), user.getEmail(), user.getRole(),
                user.getBudgetCap(), user.getTotalSpent(), user.getPhone(), user.getBio(), user.getAvatarUrl()
        );
    }

    public UserResponse updateProfile(Long id, String name, String phone, String bio, String avatarUrl) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (name != null && !name.isBlank()) user.setName(name);
        if (phone != null) user.setPhone(phone);
        if (bio != null) user.setBio(bio);
        if (avatarUrl != null) user.setAvatarUrl(avatarUrl);
        repository.save(user);
        return new UserResponse(
                user.getId(), user.getUsername(), user.getName(), user.getEmail(), user.getRole(),
                user.getBudgetCap(), user.getTotalSpent(), user.getPhone(), user.getBio(), user.getAvatarUrl()
        );
    }
}
