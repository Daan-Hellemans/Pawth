package be.kdg.integration3.pawth.repository.projection;

public record LeaderboardEntry (
        String name,
        String profilePicture,
        boolean isActive,
        long totalWalks,
        int weeklyWalks,
        int points,
        long dogCount,
        long badgeCount,
        String tierName
) {}