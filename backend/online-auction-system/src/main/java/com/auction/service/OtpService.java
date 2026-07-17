package com.auction.service;

import com.auction.entity.EmailVerification;
import com.auction.repository.EmailVerificationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpService {

    private static final SecureRandom random = new SecureRandom();
    private static final int OTP_LENGTH = 6;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Autowired
    private EmailVerificationRepository verificationRepository;

    /** Generate a numeric OTP of length OTP_LENGTH */
    public String generateOtp() {
        int number = random.nextInt((int) Math.pow(10, OTP_LENGTH));
        return String.format("%0" + OTP_LENGTH + "d", number);
    }

    /** Send a branded HTML OTP email to the provided address */
    public void sendOtpEmail(String toEmail, String otp) {
        if (mailSender == null || fromEmail == null || fromEmail.isBlank()) {
            System.err.println("WARNING: No JavaMailSender configured. Cannot send email to " + toEmail);
            System.out.println("=========================================");
            System.out.println("DEVELOPMENT MODE OTP FOR " + toEmail + ": " + otp);
            System.out.println("=========================================");
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, "BidSphere Auction");
            helper.setTo(toEmail);
            helper.setSubject("🔐 Your BidSphere Verification Code: " + otp);
            helper.setText(buildHtmlEmail(otp, toEmail), true);
            mailSender.send(message);
            System.out.println("✅ OTP email sent successfully to: " + toEmail);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            System.err.println("WARNING: Failed to send OTP email to " + toEmail + ": " + e.getMessage());
            System.out.println("=========================================");
            System.out.println("DEVELOPMENT MODE OTP FOR " + toEmail + ": " + otp);
            System.out.println("=========================================");
        }
    }

    /** Build a rich HTML email body for the OTP */
    private String buildHtmlEmail(String otp, String toEmail) {
        return "<!DOCTYPE html>" +
            "<html lang='en'>" +
            "<head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
            "<title>Email Verification</title></head>" +
            "<body style='margin:0;padding:0;background-color:#0f172a;font-family:Arial,Helvetica,sans-serif;'>" +
            "<table width='100%' cellpadding='0' cellspacing='0' style='background-color:#0f172a;padding:40px 0;'>" +
            "  <tr><td align='center'>" +
            "    <table width='600' cellpadding='0' cellspacing='0' style='max-width:600px;width:100%;background:linear-gradient(135deg,#1e293b 0%,#0f172a 100%);border-radius:16px;overflow:hidden;border:1px solid rgba(99,102,241,0.3);'>" +

            // Header
            "      <tr><td style='background:linear-gradient(135deg,#6366f1 0%,#8b5cf6 100%);padding:40px 40px 30px;text-align:center;'>" +
            "        <div style='width:60px;height:60px;background:rgba(255,255,255,0.2);border-radius:50%;margin:0 auto 16px;display:flex;align-items:center;justify-content:center;'>" +
            "          <span style='font-size:30px;'>🏷️</span>" +
            "        </div>" +
            "        <h1 style='color:#ffffff;margin:0;font-size:28px;font-weight:700;letter-spacing:-0.5px;'>BidSphere</h1>" +
            "        <p style='color:rgba(255,255,255,0.8);margin:8px 0 0;font-size:14px;'>Auction Marketplace</p>" +
            "      </td></tr>" +

            // Body
            "      <tr><td style='padding:40px;'>" +
            "        <h2 style='color:#f1f5f9;margin:0 0 12px;font-size:22px;font-weight:600;'>Verify Your Email Address</h2>" +
            "        <p style='color:#94a3b8;margin:0 0 32px;font-size:15px;line-height:1.6;'>You're just one step away from joining BidSphere! Enter the verification code below to activate your account.</p>" +

            // OTP Box
            "        <div style='background:linear-gradient(135deg,rgba(99,102,241,0.15) 0%,rgba(139,92,246,0.15) 100%);border:2px solid rgba(99,102,241,0.4);border-radius:12px;padding:32px;text-align:center;margin-bottom:32px;'>" +
            "          <p style='color:#94a3b8;margin:0 0 12px;font-size:13px;text-transform:uppercase;letter-spacing:1.5px;font-weight:600;'>Your Verification Code</p>" +
            "          <div style='font-size:48px;font-weight:800;letter-spacing:12px;color:#a5b4fc;font-family:Courier,monospace;'>" + otp + "</div>" +
            "          <p style='color:#64748b;margin:16px 0 0;font-size:13px;'>⏱️ This code expires in <strong style='color:#f59e0b;'>10 minutes</strong></p>" +
            "        </div>" +

            // Instructions
            "        <div style='background:rgba(15,23,42,0.6);border-radius:8px;padding:20px;margin-bottom:32px;'>" +
            "          <p style='color:#cbd5e1;margin:0;font-size:14px;line-height:1.7;'>" +
            "            <strong style='color:#f1f5f9;'>How to verify:</strong><br>" +
            "            1. Go back to the BidSphere registration page<br>" +
            "            2. Enter the 6-digit code shown above<br>" +
            "            3. Click <em>Verify Code</em> — you're all set!" +
            "          </p>" +
            "        </div>" +

            // Security note
            "        <div style='border-left:3px solid #f59e0b;padding-left:16px;margin-bottom:32px;'>" +
            "          <p style='color:#78716c;margin:0;font-size:13px;line-height:1.6;'>" +
            "            🔒 <strong style='color:#92400e;'>Security Notice:</strong> If you did not create an account on BidSphere, you can safely ignore this email. " +
            "            Never share this code with anyone." +
            "          </p>" +
            "        </div>" +

            "      </td></tr>" +

            // Footer
            "      <tr><td style='background:rgba(0,0,0,0.3);padding:24px 40px;text-align:center;border-top:1px solid rgba(99,102,241,0.2);'>" +
            "        <p style='color:#475569;margin:0;font-size:12px;'>This email was sent to <strong style='color:#6366f1;'>" + toEmail + "</strong></p>" +
            "        <p style='color:#334155;margin:8px 0 0;font-size:11px;'>© 2026 BidSphere Auction Marketplace. All rights reserved.</p>" +
            "      </td></tr>" +

            "    </table>" +
            "  </td></tr>" +
            "</table>" +
            "</body></html>";
    }

    /** Verify OTP — returns true if valid and not expired.
     *  Does NOT delete the record on success; the record is needed by
     *  UserService.createUserAfterVerification() to create the User.
     *  On expiry the stale record is cleaned up immediately. */
    public boolean verifyOtp(String email, String otp) {
        Optional<EmailVerification> opt = verificationRepository.findByEmailAndOtp(email, otp);
        if (opt.isPresent()) {
            EmailVerification verification = opt.get();
            if (verification.getExpiresAt().isAfter(LocalDateTime.now())) {
                // Valid — leave the record intact so UserService can read it
                return true;
            }
            // Expired — clean it up immediately
            verificationRepository.deleteByEmail(email);
        }
        return false;
    }
}

