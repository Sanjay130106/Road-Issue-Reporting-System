package com.roadissue.service;

import com.roadissue.model.User;
import com.roadissue.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Account registration and credential storage rules. */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String submittedUsername, String submittedPassword) {
        String username = submittedUsername == null ? "" : submittedUsername.trim();
        if (username.isEmpty() || submittedPassword == null || submittedPassword.isBlank()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException();
        }

        User user = new User(username, passwordEncoder.encode(submittedPassword));
        user.setRole("user");
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            // The database uniqueness constraint also protects concurrent registration attempts.
            throw new DuplicateUsernameException();
        }
    }
}
