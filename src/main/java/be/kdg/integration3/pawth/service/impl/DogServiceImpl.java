package be.kdg.integration3.pawth.service.impl;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.presentation.viewmodel.DogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.DogPreferencesForm;
import be.kdg.integration3.pawth.presentation.viewmodel.FullDogForm;
import be.kdg.integration3.pawth.repository.DogRepository;
import be.kdg.integration3.pawth.service.DogService;
import be.kdg.integration3.pawth.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.Base64;

@Service
public class DogServiceImpl implements DogService {

    private final DogRepository dogRepository;
    private final UserService userService;

    public DogServiceImpl(DogRepository dogRepository, UserService userService) {
        this.dogRepository = dogRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public Long addDog(DogForm form, MultipartFile customAvatar) {
        Dog dog = new Dog();
        dog.setUser(userService.getCurrentUser());
        dog.setPreferences(new DogPreferences());

        dog.setName(form.getName());
        dog.setBreed(form.getBreed());
        dog.setBirthdate(form.getBirthdate());
        dog.setWeight(form.getWeight());
        dog.setSex(form.getSex());

        String avatarUrl = "dogs/presets/paw.jpg";

        try {
            if (customAvatar != null && !customAvatar.isEmpty()) {
                String extension = "";
                if (customAvatar.getOriginalFilename() != null && customAvatar.getOriginalFilename().contains(".")) {
                    extension = customAvatar.getOriginalFilename()
                            .substring(customAvatar.getOriginalFilename().lastIndexOf('.'));
                }

                String base = Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(UUID.randomUUID().toString().getBytes())
                        .substring(0, 20);

                String filename = base + extension;
                Path filePath = Paths.get("uploads/images/dogs/", filename);

                Files.createDirectories(filePath.getParent());
                Files.write(filePath, customAvatar.getBytes());

                avatarUrl = "dogs/" + filename;

            } else if (form.getAvatarUrl() != null && !form.getAvatarUrl().isBlank()) {
                avatarUrl = form.getAvatarUrl().replaceAll("^/images/", "");
            }
        } catch (IOException e) {
            throw new RuntimeException("Error saving avatar", e);
        }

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

        String avatarUrl = dog.getAvatarUrl();
        if (avatarUrl != null && avatarUrl.startsWith("dogs/") && !avatarUrl.startsWith("dogs/presets/")) {
            Path avatarPath = Paths.get("uploads/images/", avatarUrl);
            try {
                Files.deleteIfExists(avatarPath);
            } catch (IOException e) {
                throw new RuntimeException("Error deleting avatar image: " + avatarPath, e);
            }
        }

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
        return List.copyOf(userService.getCurrentUser().getDogs());
    }

    @Override
    public List<String> getAvatarUrls() {
        try {
            File folder = new ClassPathResource("static/images/dogs/presets").getFile();
            return Arrays.stream(Objects.requireNonNull(folder.listFiles()))
                    .filter(File::isFile)
                    .map(file -> "dogs/presets/" + file.getName())
                    .toList();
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
    public void updateDogAvatar(Long id, String avatarUrl, MultipartFile customAvatar) {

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
        form.setName(dog.getName());
        form.setBreed(dog.getBreed());
        form.setWeight(dog.getWeight());
        form.setSex(dog.getSex());
        form.setBirthdate(dog.getBirthdate());

        form.setWeeklyGoal(preferences.getWeeklyGoal());
        form.setGoalType(preferences.getGoalType());
        form.setRouteStyle(preferences.getRouteStyle());
        form.setMaxDistance(preferences.getMaxDistance());
        if (preferences.getMaxDuration() != null)
            form.setMaxDuration((int) preferences.getMaxDuration().toMinutes());
    }

}
