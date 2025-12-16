package be.kdg.integration3.pawth.config;

import be.kdg.integration3.pawth.config.component.tier.DailyCache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager manager = new SimpleCacheManager();
        manager.setCaches(List.of(
                new DailyCache("dailyRouteGenerations"),
                new DailyCache("dailyWalkGenerations")
        ));
        return manager;
    }

}