package com.progressoft.repository;
import com.progressoft.domain.User;
import java.util.Optional;

public interface UserRepository {
    void saveUser(User user);
    Optional<User> findUserById(long id);
    Optional<User> findUserByUsername(String username);
}
