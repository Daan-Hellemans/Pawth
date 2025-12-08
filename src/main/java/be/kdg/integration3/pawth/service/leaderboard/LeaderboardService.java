package be.kdg.integration3.pawth.service.leaderboard;

import be.kdg.integration3.pawth.domain.user.LeaderboardRow;
import org.springframework.data.domain.Page;

public interface LeaderboardService {
    Page<LeaderboardRow> getLeaderboard(int page, int size, String q, String o);
    String processOrderQuery(String o);
    String getWeekRange();
}
