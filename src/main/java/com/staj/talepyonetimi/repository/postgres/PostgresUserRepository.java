package com.staj.talepyonetimi.repository.postgres;

import com.staj.talepyonetimi.model.User;
import com.staj.talepyonetimi.repository.UserRepository;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface PostgresUserRepository extends UserRepository, Repository<User, String> {
    Optional<User> findByUsernameIgnoreCase(String username);

    default Optional<User> findByUsername(String username) {
        return findByUsernameIgnoreCase(username);
    }

    default boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }
}
