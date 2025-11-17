package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.*;
import java.util.List;


public interface WalkHistoryService {
    List<Route> getWalkHistory(Integer userId);
    public Route getWalkById(int id);


    }
