package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.*;
import java.util.List;


public interface WalkHistoryService {
    List<WalkedRoute> getWalkHistory(Integer userId);
    public WalkedRoute getWalkById(int id);


    }
