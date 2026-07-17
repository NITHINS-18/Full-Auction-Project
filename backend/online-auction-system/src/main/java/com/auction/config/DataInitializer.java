package com.auction.config;

import com.auction.entity.User;
import com.auction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds initial data into the database on application startup.
 * Creates the default admin account if it does not already exist.
 *
 * Admin credentials:
 *   username : admin
 *   password : admin123
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        // Alter column size to handle Base64 image uploads in MySQL
        try {
            jdbcTemplate.execute("ALTER TABLE auctions MODIFY COLUMN image_url LONGTEXT");
            System.out.println("==> Altered auctions.image_url column to LONGTEXT successfully.");
        } catch (Exception e) {
            System.out.println("==> auctions.image_url alter skipped or failed (might already be LONGTEXT or using H2): " + e.getMessage());
        }

        // Create admin user if not present
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setName("Administrator");
            admin.setEmail("admin@auction.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEnabled(true); // enable admin for login
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("==> Admin user created: username=admin, password=admin123");
        } else {
            System.out.println("==> Admin user already exists, skipping seed.");
        }
    }
}
