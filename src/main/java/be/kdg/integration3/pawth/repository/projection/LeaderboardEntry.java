package be.kdg.integration3.pawth.repository.projection;

public record LeaderboardEntry (
        String name,
        String profilePicture,
        Long totalWalks,
        Integer points,
        Long dogCount,
        Long badgeCount,
        String tierName
) {}