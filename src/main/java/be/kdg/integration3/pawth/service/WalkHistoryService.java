package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;

import java.time.LocalDateTime;
import java.util.List;


public interface WalkHistoryService {
    List<WalkedRoute> getWalkHistory(Integer userId);
    WalkedRoute getWalkById(int id);
    void updateNote(Long walkId, String note);
    String formattedWalkDate(LocalDateTime utcDateTime, String userTimezone);

    }
