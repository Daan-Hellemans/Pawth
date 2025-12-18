package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.presentation.viewmodel.route.WalkSummary;

public interface WalkSummaryService {
    WalkSummary getWalkSummary(Long walkId);
}
