package com.progressoft.repository;
import com.progressoft.domain.User;
import java.util.Optional;

public interface UserRepository {
    User saveUser(User user);
    Optional<User> findUserById(User user);
    Optional<User> findUserByUsername(User user);
}
