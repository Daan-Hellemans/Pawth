package be.kdg.integration3.pawth.service.leaderboard;

import be.kdg.integration3.pawth.repository.projection.LeaderboardEntry;
import org.springframework.data.domain.Page;

public interface LeaderboardService {
    Page<LeaderboardEntry> getLeaderboardEntries(int page, int size, String q);
}
