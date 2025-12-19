package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.repository.route.RouteRepository;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class WalkHistoryServiceImpl implements WalkHistoryService {

    private final RouteRepository routeRepository;

    public WalkHistoryServiceImpl(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @Override
    public List<WalkedRoute> getWalkHistory(Integer userId) {
        return routeRepository.findByUserIdOrderByStartedAtDesc(userId);
    }

    @Override
    public WalkedRoute getWalkById(int id) {
        return this.routeRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void updateNote(Long walkId, String note) {
        routeRepository.updateNoteById(walkId, Strings.isBlank(note) ? null : note.trim());
    }
    @Override
    public String formattedWalkDate(LocalDateTime utcDateTime, String userTimezone) {
        if (utcDateTime == null || userTimezone == null) {
            return "";
        }
        ZoneId userZone = ZoneId.of(userTimezone);

        ZonedDateTime userDateTime = utcDateTime
                .atZone(ZoneOffset.UTC)
                .withZoneSameInstant(userZone);

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH);

        return userDateTime.format(formatter);
    }
}
