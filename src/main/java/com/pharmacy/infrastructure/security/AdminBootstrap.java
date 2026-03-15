package com.pharmacy.infrastructure.security;

import com.pharmacy.domain.model.UserAccount;
import com.pharmacy.domain.model.UserRole;
import com.pharmacy.domain.repository.UserAccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@Configuration
public class AdminBootstrap {

    @Bean
    @Transactional
    public CommandLineRunner createDefaultAdmin(UserAccountRepository userRepo,
                                                PasswordEncoder encoder) {
        return args -> {
            Optional<UserAccount> existing = userRepo.findByEmailIgnoreCase("admin@pharmacy.local");
            if (existing.isPresent()) {
                return;
            }
            UserRole adminRole = UserRole.builder()
                    .name("ROLE_ADMIN")
                    .build();
            UserAccount admin = UserAccount.builder()
                    .email("admin@pharmacy.local")
                    .passwordHash(encoder.encode("admin"))
                    .fullName("Default Admin")
                    .enabled(true)
                    .build();
            admin.addRole(adminRole);
            userRepo.save(admin);
        };
    }
}

