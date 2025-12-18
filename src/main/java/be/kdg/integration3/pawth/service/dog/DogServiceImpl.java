package be.kdg.integration3.pawth.service.dog;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.GoalType;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.DogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.DogPreferencesForm;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.FullDogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.WeeklyProgressViewModel;
import be.kdg.integration3.pawth.repository.DogRepository;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.repository.WalkedRouteRepository;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.tier.TierService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class DogServiceImpl implements DogService {

    private final DogRepository dogRepository;
    private final UserService userService;
    private final TierService tierService;
    private final WalkedRouteRepository walkedRouteRepository;

    @Override
    @Transactional
    public Long addDog(DogForm form, MultipartFile customAvatar) {
        User user = userService.getCurrentUser();
        if (user.getDogs().size() >= tierService.getCurrentTier().getMaxDogs())
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Limit reached for dogs");

        Dog dog = new Dog();
        dog.setUser(user);
        dog.setPreferences(new DogPreferences());

        dog.setName(form.getName());
        dog.setBreed(form.getBreed());
        dog.setBirthdate(form.getBirthdate());
        dog.setWeight(form.getWeight());
        dog.setSex(form.getSex());

        String avatarUrl = buildAvatarUrl(form.getAvatarUrl(), customAvatar);

        dog.setAvatarUrl(avatarUrl);
        dogRepository.save(dog);
        return dog.getId();
    }

    @Override
    @Transactional
    public void updateDog(Long dogId, FullDogForm form) {
        Dog dog = dogRepository.findById(dogId)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + dogId));
        DogPreferences preferences = dog.getPreferences();
        map(form, dog, preferences);
        dogRepository.save(dog);
    }

    @Override
    @Transactional
    public void removeDog(Long dogId) {
        Dog dog = dogRepository.findById(dogId)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + dogId));
        deleteCustomAvatarIfExists(dog.getAvatarUrl());
        dogRepository.deleteById(dogId);
    }

    @Override
    public Dog getDogById(Long dogId) {
        return dogRepository.findById(dogId)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + dogId));
    }

    @Override
    @Transactional
    public List<Dog> getCurrentUsersDogs() {
        return new ArrayList<>(userService.getCurrentUser().getDogs());
    }

    @Override
    @Transactional
    public List<Dog> getCurrentUsersDogsSorted() {
        List<Dog> dogs = getCurrentUsersDogs();
        dogs.sort(Comparator.comparing(
                Dog::getName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
        ));
        return dogs;
    }

    @Override
    public List<String> getAvatarUrls() {
        try {
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:static/images/dogs/presets/*");
            return Arrays.stream(resources).map(Resource::getFilename).filter(Objects::nonNull)
                    .map(name -> "dogs/presets/" + name).toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    @Override
    @Transactional
    public void addPreferences(Long dogId, DogPreferencesForm form) {
        Dog dog = dogRepository.findById(dogId)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + dogId));

        DogPreferences preferences = new DogPreferences();
        preferences.setWeeklyGoal(form.getWeeklyGoal());
        preferences.setGoalType(form.getGoalType());
        preferences.setMaxDistance(form.getMaxDistance());
        preferences.setRouteStyle(form.getRouteStyle());

        if (form.getMaxDuration() != null)
            preferences.setMaxDuration(Duration.ofMinutes(form.getMaxDuration()));

        dog.setPreferences(preferences);
        dogRepository.save(dog);
    }

    @Override
    @Transactional
    public FullDogForm getDogByIdWithPreferencesAsForm(Long id) {
        FullDogForm form = new FullDogForm();
        Dog dog = getDogById(id);
        DogPreferences preferences = dog.getPreferences();
        map(dog, preferences, form);
        return form;
    }

    @Override
    @Transactional
    public void updateDogAvatar(Long id, String avatarUrl, MultipartFile customAvatar) {
        Dog dog = dogRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + id));

        String oldAvatarUrl = dog.getAvatarUrl();
        String newAvatarUrl = buildAvatarUrl(avatarUrl, customAvatar);

        deleteCustomAvatarIfExists(oldAvatarUrl);
        dog.setAvatarUrl(newAvatarUrl);
        dogRepository.save(dog);
    }

    @Override
    public void map(FullDogForm form, Dog dog, DogPreferences preferences) {
        dog.setName(form.getName());
        dog.setBreed(form.getBreed());
        dog.setWeight(form.getWeight());
        dog.setSex(form.getSex());
        dog.setBirthdate(form.getBirthdate());

        preferences.setWeeklyGoal(form.getWeeklyGoal());
        preferences.setGoalType(form.getGoalType());
        preferences.setRouteStyle(form.getRouteStyle());
        preferences.setMaxDistance(form.getMaxDistance());
        if (form.getMaxDuration() != null)
            preferences.setMaxDuration(Duration.ofMinutes(form.getMaxDuration()));
    }

    @Override
    public void map(Dog dog, DogPreferences preferences, FullDogForm form) {
        form.setAvatarUrl(dog.getAvatarUrl());

        form.setWeeklyGoal(preferences.getWeeklyGoal());
        form.setGoalType(preferences.getGoalType());
        form.setRouteStyle(preferences.getRouteStyle());
        form.setMaxDistance(preferences.getMaxDistance());

        form.setName(dog.getName());
        form.setBreed(dog.getBreed());
        form.setWeight(dog.getWeight());
        form.setSex(dog.getSex());
        form.setBirthdate(dog.getBirthdate());

        if (preferences.getMaxDuration() != null)
            form.setMaxDuration((int) preferences.getMaxDuration().toMinutes());
    }

    @Override
    public void save(Dog dog) {
        dogRepository.save(dog);
    }

    private String buildAvatarUrl(String avatarUrl, MultipartFile customAvatar) {
        try {
            if (customAvatar != null && !customAvatar.isEmpty())
                return saveCustomAvatar(customAvatar);
            if (avatarUrl != null && !avatarUrl.isBlank())
                return avatarUrl.replaceAll("^/images/", "");
            return "dogs/presets/paw.jpg";
        } catch (IOException e) {
            throw new RuntimeException("Error saving avatar", e);
        }
    }

    @Transactional
    public WeeklyProgressViewModel getWeeklyProgressForUser(Long userId) {
        WeeklyProgressViewModel result = new WeeklyProgressViewModel();
        fillProgress(userId, GoalType.METERS, dogRepository::sumDistanceByDogIds, result.getDistance());
        fillProgress(userId, GoalType.TIMES, dogRepository::countWalksByDogIds, result.getTimes());
        fillProgress(userId, GoalType.MINUTES, dogRepository::sumDurationByDogIds, result.getDuration());
        return result;
    }

    @Override
    public Long getOwnerIdByDogId(Long dogId) {
        return dogRepository.findOwnerIdById(dogId);
    }

    @Override
    @Transactional
    public int getWalkDistanceFor(Dog dog) {
        DogPreferences prefs = dog.getPreferences();
        int goal = prefs.getWeeklyGoal();
        int daysLeft = 8 - LocalDate.now().getDayOfWeek().getValue();

        return switch (prefs.getGoalType()) {
            case METERS -> (goal - getDistanceForDog(dog)) / daysLeft;
            case MINUTES -> (goal - (int) (getDurationForDog(dog) * AVERAGE_SPEED)) / daysLeft;
            case TIMES -> BASE_DISTANCE * (goal - getWalkCountForDog(dog));
            case null -> DEFAULT_DISTANCE;
        };
    }

    private int getDistanceForDog(Dog dog) {
        List<Object[]> rows = dogRepository.sumDistanceByDogIds(List.of(dog.getId()));
        if (rows == null || rows.isEmpty() || rows.get(0)[1] == null)
            return 0;
        return ((Number) rows.get(0)[1]).intValue();
    }

    private int getDurationForDog(Dog dog) {
        List<Object[]> rows = dogRepository.sumDurationByDogIds(List.of(dog.getId()));
        if (rows == null || rows.isEmpty() || rows.get(0)[1] == null)
            return 0;
        return ((Number) rows.get(0)[1]).intValue();
    }

    private int getWalkCountForDog(Dog dog) {
        List<Object[]> rows = dogRepository.countWalksByDogIds(List.of(dog.getId()));
        if (rows == null || rows.isEmpty() || rows.get(0)[1] == null)
            return 0;
        return ((Number) rows.get(0)[1]).intValue();
    }

    private void fillProgress(Long userId, GoalType goalType, Function<List<Long>, List<Object[]>> achievedFetcher, WeeklyProgressViewModel.Goal progress) {
        List<Object[]> goals = dogRepository.findDogIdAndTargetByUserAndType(userId, goalType);
        if (goals.isEmpty()) return;

        List<Long> dogIds = new ArrayList<>();
        long targetSum = 0L;

        for (Object[] row : goals) {
            Number target = (Number) row[1];
            dogIds.add(((Number) row[0]).longValue());
            targetSum += (target == null ? 0L : target.longValue());
        }

        progress.setTarget(targetSum);
        List<Object[]> achievedRows = achievedFetcher.apply(dogIds);

        double achievedSum = 0;
        for (Object[] r : achievedRows) {
            Number achieved = (Number) r[1];
            achievedSum += (achieved == null ? 0 : achieved.doubleValue());
        }

        progress.setAchieved((long) achievedSum);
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
        Path filePath = Paths.get("uploads/images/dogs/", filename);

        Files.createDirectories(filePath.getParent());
        Files.write(filePath, customAvatar.getBytes());

        return "dogs/" + filename;
    }

    private void deleteCustomAvatarIfExists(String avatarUrl) {
        if (avatarUrl != null && avatarUrl.startsWith("dogs/") && !avatarUrl.startsWith("dogs/presets/")) {
            Path avatarPath = Paths.get("uploads/images/", avatarUrl);
            try {
                Files.deleteIfExists(avatarPath);
            } catch (IOException e) {
                throw new RuntimeException("Error deleting avatar image: " + avatarPath, e);
            }
        }
    }

}
