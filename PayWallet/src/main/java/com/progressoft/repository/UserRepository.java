package com.progressoft.repository;
import com.progressoft.domain.User;
import java.util.Optional;

public interface UserRepository {
    User saveUser(User user);
    Optional<User> findUserById(Long userId);
    Optional<User> findUserByUsername(String username);
}
