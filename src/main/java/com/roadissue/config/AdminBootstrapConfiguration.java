package com.roadissue.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.roadissue.model.User;
import com.roadissue.repository.UserRepository;

/** Optionally creates the first administrator from private environment configuration. */
@Configuration
public class AdminBootstrapConfiguration {

    @Bean
    ApplicationRunner bootstrapAdministrator(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${roadissue.bootstrap-admin.username:}") String configuredUsername,
            @Value("${roadissue.bootstrap-admin.password:}") String configuredPassword) {
        return arguments -> {
            boolean hasUsername = configuredUsername != null && !configuredUsername.isBlank();
            boolean hasPassword = configuredPassword != null && !configuredPassword.isBlank();
            if (!hasUsername && !hasPassword) {
                return;
            }
            if (!hasUsername || !hasPassword) {
                throw new IllegalStateException(
                        "Set both ROAD_ISSUE_ADMIN_USERNAME and ROAD_ISSUE_ADMIN_PASSWORD to bootstrap an administrator.");
            }
            if (userRepository.existsByRole("admin")) {
                return;
            }

            String username = configuredUsername.trim();
            if (userRepository.existsByUsername(username)) {
                throw new IllegalStateException("The configured administrator username is already in use.");
            }

            User administrator = new User(username, passwordEncoder.encode(configuredPassword));
            administrator.setRole("admin");
            userRepository.saveAndFlush(administrator);
        };
    }
}
