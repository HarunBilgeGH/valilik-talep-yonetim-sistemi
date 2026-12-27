package com.staj.talepyonetimi.service;

import com.staj.talepyonetimi.enums.Role;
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

    public Session login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        User user = userRepository.findByUsername(username).orElse(null);
        if (!eligible(user) || user.getPassword() == null || !encoder.matches(password, user.getPassword())) {
            return null;
        }
        return new Session(user);
    }

    static boolean eligible(User user) {
        return user != null && user.getId() != null && user.getRole() != null
                && Boolean.TRUE.equals(user.isActive())
                && (user.isAdmin() || (user.getDepartment() != null
                    && user.getDepartment().getId() != null && user.getDepartment().isActive()));
    }

    public static final class Session implements AutoCloseable {
        private final String userId;
        private final Role role;
        private final String fullName;
        private boolean closed;

        private Session(User user) {
            userId = user.getId();
            role = user.getRole();
            fullName = user.getFullName();
        }

        public Role role() {
            return role;
        }

        public String fullName() {
            return fullName;
        }

        User resolve(UserRepository users) {
            if (closed) {
                return null;
            }
            return users.findById(userId).filter(AuthenticationService::eligible)
                    .filter(user -> user.getRole() == role).orElse(null);
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
