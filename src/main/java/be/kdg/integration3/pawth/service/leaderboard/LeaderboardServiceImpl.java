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

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final LeaderboardRepository repository;

    private static final String DEFAULT_ORDER_QUERY = "1d-2d";
    private static final Pattern ORDER_PATTERN = Pattern.compile("(\\d+)([ad])");

    @Override
    @Transactional
    public Page<LeaderboardRow> getLeaderboard(int page, int size, String q, String o) {
        Sort sort = parseSort(o);
        Pageable pageable = PageRequest.of(page, size, sort);
        return q == null || q.isBlank()
                ? repository.findAll(pageable)
                : repository.findByNameContainingIgnoreCase(q, pageable);
    }

    @Override
    public String processOrderQuery(String o) {
        return o == null || o.isBlank() ? DEFAULT_ORDER_QUERY : o;
    }

    @Override
    public String getWeekRange() {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(java.time.DayOfWeek.MONDAY);
        LocalDate endOfWeek = today.with(java.time.DayOfWeek.SUNDAY);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy");
        return startOfWeek.format(formatter) + " – " + endOfWeek.format(formatter);
    }

    private Sort parseSort(String s) {
        if (s == null || s.isBlank())
            return Sort.by("points").descending();
        return Arrays.stream(s.split("-"))
                .map(this::parseOrderToken)
                .filter(Objects::nonNull)
                .reduce(Sort.unsorted(), Sort::and);
    }

    private Sort parseOrderToken(String token) {
        Matcher m = ORDER_PATTERN.matcher(token);
        if (!m.matches()) return null;

        int index = Integer.parseInt(m.group(1));
        char dir = m.group(2).charAt(0);

        return parseDirection(getColumnName(index), dir);
    }

    private Sort parseDirection(String column, char dir) {
        return dir == 'a'
                ? Sort.by(column).ascending()
                : Sort.by(column).descending();
    }

    private String getColumnName(int index) {
        Field[] fields = LeaderboardRow.class.getDeclaredFields();
        return fields[index].getName();
    }

}
