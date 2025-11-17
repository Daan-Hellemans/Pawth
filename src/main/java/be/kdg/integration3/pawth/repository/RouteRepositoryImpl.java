package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.database.Route;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class RouteRepositoryImpl implements RouteRepository {

    @Override
    public void save(Route route) {
        //TODO: implement save to the database
        System.out.println("Route data is in the repository");
    }
}
