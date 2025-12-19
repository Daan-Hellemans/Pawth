package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.presentation.viewmodel.route.WalkSummary;
import be.kdg.integration3.pawth.repository.route.WalkedRouteRepository;
import be.kdg.integration3.pawth.service.route.WalkSummaryService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WalkSummaryServiceImpl implements WalkSummaryService {
    private final WalkedRouteRepository walkedRouteRepository;

    public WalkSummaryServiceImpl(WalkedRouteRepository walkedRouteRepository) {
        this.walkedRouteRepository = walkedRouteRepository;
    }

    @Override
    public WalkSummary getWalkSummary(Long walkId) {
        List<Object[]> result = walkedRouteRepository.getSummaryForWalk(walkId);
        if (result == null || result.isEmpty()) {
            return null; // or throw an exception / return default
        }

        Object[] row = result.get(0);

        Long   walkIdValue   = row[0] == null ? null : ((Number) row[0]).longValue();
        Double totalDistance = row[1] == null ? null : ((Number) row[1]).doubleValue();
        Long   duration      = row[2] == null ? null : ((Number) row[2]).longValue();
        Double avgSpeed      = row[3] == null ? null : ((Number) row[3]).doubleValue();

        return new WalkSummary(
                walkIdValue,
                totalDistance,
                duration,
                avgSpeed
        );
    }
}