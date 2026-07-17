package com.auction.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.auction.entity.EmailVerification;

import org.springframework.transaction.annotation.Transactional;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {
    Optional<EmailVerification> findTopByEmailOrderByCreatedAtDesc(String email);
    Optional<EmailVerification> findByEmailAndOtp(String email, String otp);
    
    @Transactional
    void deleteByEmail(String email);
}
