package com.staj.talepyonetimi.service;

import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.staj.talepyonetimi.model.User;
import com.staj.talepyonetimi.repository.UserRepository;

public class AuthenticationService {
    private final UserRepository userRepository;

    private final PasswordEncoder encoder;

    public AuthenticationService(UserRepository userRepository, PasswordEncoder encoder) {
        this.encoder = encoder;
        this.userRepository = userRepository;
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        Optional<User> userOptional =
            userRepository.findByUsername(username);

        if (userOptional.isEmpty()) {
            return null;
        }

        User user = userOptional.get();

        if (!Boolean.TRUE.equals(user.isActive())
                || user.getPassword() == null
                || !encoder.matches(password, user.getPassword())) {
            return null;
        }

        return user;
    }
}
