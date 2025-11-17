package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.User;

public interface UserService {
    User getCurrentUser();

    User registerUser(String username, String email, String password, String name);

    User findByUsername(String username);
}
