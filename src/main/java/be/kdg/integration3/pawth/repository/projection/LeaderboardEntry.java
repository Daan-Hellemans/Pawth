package be.kdg.integration3.pawth.repository.projection;

public record LeaderboardEntry (
        String name,
        int totalWalks,
        int points
) {}