package be.kdg.integration3.pawth.service.users;

import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.presentation.viewmodel.FullUserForm;
import be.kdg.integration3.pawth.presentation.viewmodel.users.FullUserForm;
import jakarta.transaction.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface UserService {
    User getCurrentUser();
    void registerUser(String username, String email, String password, String name, String timezone);
    String generateUniqueAnonymousName();
    User findByUsername(String username);
    User findByName(String name);
    User findById(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    void save(User user);

    @Transactional
    FullUserForm getUserProfileAsForm();

    @Transactional
    void updateUserProfile(FullUserForm form);

    @Transactional
    void updateProfilePicture(String avatarUrl, MultipartFile customAvatar);

    @Transactional
    String regenerateRandomName();

    List<String> getAvatarUrls();
    List<EarnedBadge> getUserBadges(User user);
    EarnedBadge getEarnedBadge(Long userId, Long achievementId);
    void setCurrentUserActive();
}
