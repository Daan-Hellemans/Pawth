package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class AnonymizerService {

    private final List<String> adjectives;
    private final List<String> nouns;
    private final UserRepository userRepository;

    public AnonymizerService(
            @Value("classpath:static/anonymous-names/adjectives.txt") Resource adjectivesResource,
            @Value("classpath:static/anonymous-names/nouns.txt") Resource nounsResource,
            UserRepository userRepository) throws IOException {
        this.adjectives = loadWordsFromResource(adjectivesResource);
        this.nouns = loadWordsFromResource(nounsResource);
        this.userRepository = userRepository;
    }

    private List<String> loadWordsFromResource(Resource resource) throws IOException {
        List<String> words = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    words.add(line);
                }
            }
        }

        return words;
    }

    public String generateUniqueAnonymousName() {
        Random random = new Random();
        String name;
        int maxAttempts = 100;
        int attempt = 0;

        do {
            String adjective1 = adjectives.get(random.nextInt(adjectives.size()));
            String adjective2 = adjectives.get(random.nextInt(adjectives.size()));
            String noun = nouns.get(random.nextInt(nouns.size()));
            int number = random.nextInt(99) + 1;
            name = String.format("%s%s%s%02d", adjective1, adjective2, noun, number);
            attempt++;

            if (attempt >= maxAttempts) {
                name = name + System.currentTimeMillis() % 1000;
                break;
            }
        } while (userRepository.findByName(name).isPresent());

        return name;
    }
}
