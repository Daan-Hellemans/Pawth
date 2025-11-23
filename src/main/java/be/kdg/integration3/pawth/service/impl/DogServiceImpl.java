package be.kdg.integration3.pawth.service.impl;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.presentation.viewmodel.DogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.DogPreferencesForm;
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
    public void updateDog(Long dogId, DogForm updatedDog) {
        Dog existingDog = dogRepository.findById(dogId)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + dogId));

        existingDog.setName(updatedDog.getName());
        // existingDog.setAvatarUrl(updatedDog.getAvatarUrl());
        existingDog.setBreed(updatedDog.getBreed());
        existingDog.setWeight(updatedDog.getWeight());
        existingDog.setSex(updatedDog.getSex());
        existingDog.setBirthdate(updatedDog.getBirthdate());
        // existingDog.setPreferences(updatedDog.getPreferences());
    }

    @Override
    @Transactional
    public void removeDog(Long dogId) {
        if (!dogRepository.existsById(dogId)) {
            throw new IllegalArgumentException("Dog not found with id: " + dogId);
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

        DogPreferences prefs = dog.getPreferences();
        if (prefs == null) {
            prefs = new DogPreferences();
            dog.setPreferences(prefs);
        }

        prefs.setMaxDistance(form.getMaxDistance());

        // duration is stored in seconds in the form
        prefs.setMaxDuration(Duration.ofSeconds(form.getMaxDuration()));

        // StepType enum
        if (form.getRouteStyle() != null) {
            prefs.setRouteStyle(form.getRouteStyle());
        }

        prefs.setWeeklyGoal(form.getWeeklyGoal());
        prefs.setGoalType(form.getGoalType());

        // Explicitly save to ensure embedded is flushed
        dogRepository.save(dog);
    }

}
