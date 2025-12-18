package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.repository.RouteRepository;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;

import java.util.List;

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
}
