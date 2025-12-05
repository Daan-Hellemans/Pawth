package be.kdg.integration3.pawth.service.leaderboard;

import be.kdg.integration3.pawth.repository.projection.LeaderboardEntry;
import be.kdg.integration3.pawth.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class LeaderboardServiceImpl implements LeaderboardService {

    private final UserRepository repository;

    public LeaderboardServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Page<LeaderboardEntry> getLeaderboardEntries(int page, int size, String q) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.fetchLeaderboard(pageable, q);
    }

}
