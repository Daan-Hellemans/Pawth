package be.kdg.integration3.pawth.service.leaderboard;

import be.kdg.integration3.pawth.domain.user.LeaderboardRow;
import be.kdg.integration3.pawth.repository.LeaderboardRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final LeaderboardRepository repository;

    @Override
    @Transactional
    public Page<LeaderboardRow> getLeaderboard(int page, int size, String q, String o) {
        Sort sort = parseSort(o);
        Pageable pageable = PageRequest.of(page, size, sort);
        if (q == null || q.isBlank())
            return repository.findAll(pageable);
        return repository.findByNameContainingIgnoreCase(q, pageable);
    }

    private Sort parseSort(String s) {
        if (s == null || s.isBlank())
            return Sort.by("points").descending();

        Sort sort = Sort.unsorted();
        for (String part : s.split("-")) {
            if (!part.matches("\\d+[ad]")) continue;

            int index = Integer.parseInt(part.substring(0, part.length() - 1));
            char direction = part.charAt(part.length() - 1);

            String column = LeaderboardRow.class.getDeclaredFields()[index].getName();

            sort = sort.and(direction == 'a'
                    ? Sort.by(column).ascending()
                    : Sort.by(column).descending());
        }
        return sort;
    }

}
