package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.user.User;

public interface UserService {
    User getCurrentUser();

    void registerUser(String username, String email, String password, String name);

    User findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    void save(User user);
}
