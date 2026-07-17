package com.auction.online_auction_system;

import com.auction.entity.User;
import com.auction.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

@SpringBootTest(classes = OnlineAuctionSystemApplication.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:mysql://localhost:3306/auctiondb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true",
    "spring.datasource.username=root",
    "spring.datasource.password=nithin",
    "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect",
    "spring.jpa.hibernate.ddl-auto=update",
    "razorpay.key.id=dummy_key",
    "razorpay.key.secret=dummy_secret"
})
public class DbCheckTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void inspectDatabase() throws Exception {
        System.out.println("====== DB TABLES INSPECTION ======");
        try (Connection conn = dataSource.getConnection()) {
            try (ResultSet rs = conn.getMetaData().getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    System.out.println("Table found in DB: " + rs.getString("TABLE_NAME"));
                }
            }
            
            // Check if admins table exists in DB directly
            boolean adminsTableExists = false;
            try (ResultSet rs = conn.getMetaData().getTables(null, null, "admins", new String[]{"TABLE"})) {
                if (rs.next()) {
                    adminsTableExists = true;
                }
            }
            
            System.out.println("Does 'admins' table exist? " + adminsTableExists);
            if (adminsTableExists) {
                System.out.println("--- Content of admins table ---");
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT * FROM admins")) {
                    int cols = rs.getMetaData().getColumnCount();
                    while (rs.next()) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 1; i <= cols; i++) {
                            sb.append(rs.getMetaData().getColumnName(i)).append("=").append(rs.getObject(i)).append(", ");
                        }
                        System.out.println(sb.toString());
                    }
                }
            }
        }

        System.out.println("--- Content of users table ---");
        List<User> users = userRepository.findAll();
        for (User u : users) {
            System.out.println("User: id=" + u.getId() + ", username=" + u.getUsername() + ", email=" + u.getEmail() + 
                               ", role=" + u.getRole() + ", enabled=" + u.isEnabled() + ", passwordHash=" + u.getPassword());
        }

        System.out.println("====== SEEDING / FIXING ALL USERS ======");
        List<User> allUsers = userRepository.findAll();
        for (User u : allUsers) {
            boolean changed = false;
            if (!u.isEnabled()) {
                u.setEnabled(true);
                changed = true;
            }
            if (changed) {
                userRepository.save(u);
                System.out.println("Enabled user: " + u.getUsername());
            }
        }

        System.out.println("====== SEEDING / FIXING ADMIN ======");
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
            admin.setName("Administrator");
            admin.setEmail("admin@auction.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEnabled(true);
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("Seeded admin user as it did not exist.");
        } else {
            boolean updated = false;
            if (!admin.isEnabled()) {
                admin.setEnabled(true);
                updated = true;
                System.out.println("Enabled existing admin user.");
            }
            if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
                admin.setRole("ADMIN");
                updated = true;
                System.out.println("Updated admin user role to ADMIN.");
            }
            // Check password matches admin123
            if (!passwordEncoder.matches("admin123", admin.getPassword())) {
                admin.setPassword(passwordEncoder.encode("admin123"));
                updated = true;
                System.out.println("Updated admin password to encoded 'admin123'.");
            }
            if (updated) {
                userRepository.save(admin);
            } else {
                System.out.println("Admin user was already correct, enabled, and password matched.");
            }
        }
    }
}
