package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.UserProfile;
import org.springframework.stereotype.Service;

@Service
public class TestUserServiceImpl implements UserService {
    @Override
    public UserProfile getCurrentUser() {
        UserProfile user = new UserProfile();
        user.setId(1);
        user.setUsername("testuser");
        user.setEmail("test@pawth.com");
        user.setName("Test User");
        user.setBio("I'm just a little guy!");
        user.setProfilePicture("/images/test-user-profile.jpg");
        user.setActive(true);

        return user;
    }
}


