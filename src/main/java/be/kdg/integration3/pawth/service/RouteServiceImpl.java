package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.Route;
import be.kdg.integration3.pawth.repository.RouteRepository;
import org.springframework.stereotype.Service;

@Service
public class RouteServiceImpl implements RouteService {
    private RouteRepository routeRepository;

    public RouteServiceImpl(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @Override
    public void saveRoute(Route route) {
        routeRepository.save(route);
    }
}
