package be.kdg.integration3.pawth.service.users;

import be.kdg.integration3.pawth.domain.badge.Achievement;
import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.exceptions.EmailTakenException;
import be.kdg.integration3.pawth.exceptions.UserNotFoundException;
import be.kdg.integration3.pawth.exceptions.UsernameTakenException;
import be.kdg.integration3.pawth.presentation.viewmodel.users.FullUserForm;
import be.kdg.integration3.pawth.repository.UserRepository;
import be.kdg.integration3.pawth.repository.achievements.EarnedBadgeRepository;
import be.kdg.integration3.pawth.service.AnonymizerService;
import be.kdg.integration3.pawth.service.tier.TierService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AnonymizerService anonymizerService;
    private final EarnedBadgeRepository earnedBadgeRepository;
    private final TierService tierService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                          AnonymizerService anonymizerService, EarnedBadgeRepository earnedBadgeRepository,
                          @Lazy TierService tierService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.anonymizerService = anonymizerService;
        this.earnedBadgeRepository = earnedBadgeRepository;
        this.tierService = tierService;
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new UserNotFoundException("anonymousUser");
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    @Override
    public void registerUser(String username, String email, String password, String name, String timezone) {
        if (userRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailTakenException(email);
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setName(generateUniqueAnonymousName());
        UserPreferences userPreferences = new UserPreferences();
        userPreferences.setTimezoneCode(timezone);
        user.setPreferences(userPreferences);
        userRepository.save(user);
    }

    @Override
    public String generateUniqueAnonymousName() {
        String name;
        int maxAttempts = 100;
        int attempt = 0;

        do {
            name = anonymizerService.generateAnonymousName();
            attempt++;

            if (attempt >= maxAttempts) {
                log.info("Hit maximum tries to generate unique name. Using fallback option");
                name = name + System.currentTimeMillis() % 1000;
                break;
            }
        } while (userRepository.findByName(name).isPresent());
        log.info("Generated name after {} attempt(s)", attempt);
        return name;
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public User findByName(String name) {
        return userRepository.findByName(name).orElse(null);
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void save(User user) {
        userRepository.save(user);
    }

    @Transactional
    @Override
    public FullUserForm getUserProfileAsForm() {
        User user = getCurrentUser();
        FullUserForm form = new FullUserForm();
        UserPreferences prefs = user.getPreferences();
        if (prefs == null) prefs = new UserPreferences();
        map(user, prefs, form);
        return form;
    }

    @Transactional
    @Override
    public void updateUserProfile(FullUserForm form) {
        User user = getCurrentUser();
        UserPreferences prefs = user.getPreferences();
        if (prefs == null) prefs = new UserPreferences();

        map(form, user, prefs);

        if (form.getNewPassword() != null && !form.getNewPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(form.getNewPassword()));
        }

        user.setPreferences(prefs);
        userRepository.save(user);
    }

    @Transactional
    @Override
    public void updateProfilePicture(String avatarUrl, MultipartFile customAvatar) {
        User user = getCurrentUser();
        String newAvatarUrl = buildAvatarUrl(avatarUrl, customAvatar);

        deleteCustomAvatarIfExists(user.getProfilePictureUrl());
        user.setProfilePictureUrl(newAvatarUrl);
        userRepository.save(user);
    }

    @Transactional
    @Override
    public String regenerateRandomName() {
        User user = getCurrentUser();
        String newName = generateUniqueAnonymousName();
        user.setName(newName);
        userRepository.save(user);
        return newName;
    }

    @Override
    public List<String> getAvatarUrls() {
        try {
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:static/images/users/presets/*");
            return Arrays.stream(resources).map(Resource::getFilename).filter(Objects::nonNull)
                    .map(name -> "users/presets/" + name).toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private void map(FullUserForm form, User user, UserPreferences prefs) {
        if (form.getName() != null && !form.getName().isBlank()) {
            user.setName(form.getName());
        } else {
            user.setName(user.getUsername());
        }

        user.setEmail(form.getEmail());
        user.setBio(form.getBio());

        prefs.setTimezoneCode(form.getTimezoneCode());
        prefs.setUnits(form.getUnits());
        prefs.setRemindersEnabled(form.getRemindersEnabled());
        prefs.setReminderTime(form.getReminderTime());
        prefs.setLitRoutesPreferred(form.getLitRoutesPreferred());
        prefs.setPreferredDailyWalks(form.getPreferredDailyWalks());
    }


    private void map(User user, UserPreferences prefs, FullUserForm form) {
        form.setName(user.getName());

        form.setEmail(user.getEmail());
        form.setBio(user.getBio());
        form.setProfilePictureUrl(user.getProfilePictureUrl());

        form.setTimezoneCode(prefs.getTimezoneCode());
        form.setUnits(prefs.getUnits());
        form.setRemindersEnabled(prefs.getRemindersEnabled());
        form.setReminderTime(prefs.getReminderTime());
        form.setLitRoutesPreferred(prefs.getLitRoutesPreferred());
        form.setPreferredDailyWalks(prefs.getPreferredDailyWalks());
    }


    private String buildAvatarUrl(String avatarUrl, MultipartFile customAvatar) {
        try {
            if (customAvatar != null && !customAvatar.isEmpty())
                return saveCustomAvatar(customAvatar);
            if (avatarUrl != null && !avatarUrl.isBlank())
                return avatarUrl.replaceAll("^/images/", "");
            return "users/presets/default.jpg";
        } catch (IOException e) {
            throw new RuntimeException("Error saving avatar", e);
        }
    }

    private String saveCustomAvatar(MultipartFile customAvatar) throws IOException {
        String extension = "";
        if (customAvatar.getOriginalFilename() != null && customAvatar.getOriginalFilename().contains(".")) {
            extension = customAvatar.getOriginalFilename().substring(customAvatar.getOriginalFilename().lastIndexOf('.'));
        }

        String base = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(UUID.randomUUID().toString().getBytes())
                .substring(0, 20);

        String filename = base + extension;
        Path filePath = Paths.get("uploads/images/users/", filename);

        Files.createDirectories(filePath.getParent());
        Files.write(filePath, customAvatar.getBytes());

        return "users/" + filename;
    }

    private void deleteCustomAvatarIfExists(String avatarUrl) {
        if (avatarUrl != null && avatarUrl.startsWith("users/") && !avatarUrl.startsWith("users/presets/")) {
            Path avatarPath = Paths.get("uploads/images/", avatarUrl);
            try {
                Files.deleteIfExists(avatarPath);
            } catch (IOException e) {
                throw new RuntimeException("Error deleting avatar image: " + avatarPath, e);
            }
        }
    }

    @Override
    public List<EarnedBadge> getUserBadges(User user) {
        return earnedBadgeRepository.findAllByUserId(user.getId());

    }

    @Override
    public EarnedBadge getEarnedBadge(Long userId, Long achievementId) {
        return earnedBadgeRepository.findAllByUserId(userId).stream()
                .filter(eb -> eb.getBadge().getId().equals(achievementId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Achievement> getUserAchievements(User user) {
        if (user == null) {
            log.debug("User is null, returning empty achievements list");
            return List.of();
        }

        List<EarnedBadge> earnedBadges = getUserBadges(user);

        if (!tierService.getCurrentTier().isHasBadges()) {
            log.debug("User {} tier does not have badges feature", user.getUsername());
            return List.of();
        }

        return earnedBadges.stream()
                .map(EarnedBadge::getBadge)
                .toList();
    }

    @Override
    @Transactional
    public void setCurrentUserActive() {
        try {
            User user = getCurrentUser();
            if (user.isActive()) return;
            user.setActive(true);
            userRepository.save(user);
        } catch (Exception ignored) { }
    }

}