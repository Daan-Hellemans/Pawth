package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.user.LeaderboardRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeaderboardRepository extends PagingAndSortingRepository<LeaderboardRow, Long> {
    Page<LeaderboardRow> findByNameContainingIgnoreCase(String q, Pageable pageable);
}