package be.kdg.integration3.pawth.service.leaderboard;

import be.kdg.integration3.pawth.repository.projection.LeaderboardEntry;

import java.util.List;

public interface LeaderboardService {
    List<LeaderboardEntry> getLeaderboardEntries();
}
