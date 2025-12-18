package be.kdg.integration3.pawth.service.route.decorator;

import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteGenerator;

public abstract class RouteGeneratorDecorator implements RouteGenerator {
    protected final RouteGenerator delegate;

    protected RouteGeneratorDecorator(RouteGenerator delegate) {
        this.delegate = delegate;
    }

    @Override
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator) {
        return delegate.generate(start, targetDistance, generator);
    }
}
