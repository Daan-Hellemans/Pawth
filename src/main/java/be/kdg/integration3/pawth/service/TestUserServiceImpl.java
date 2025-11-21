package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.user.User;

public class TestUserServiceImpl implements UserService {
    @Override
    public User getCurrentUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@pawth.com");
        user.setName("Test User");
        user.setBio("I'm just a little guy!");
        user.setProfilePictureUrl("/images/test-user-profile.jpg");
        user.setActive(true);

        return user;
    }

    @Override
    public void registerUser(String username, String email, String password, String name) {
    }

    @Override
    public User findByUsername(String username) {
        return null;
    }

    @Override
    public boolean existsByUsername(String username) {
        return false;
    }

    @Override
    public boolean existsByEmail(String email) {
        return false;
    }
}


