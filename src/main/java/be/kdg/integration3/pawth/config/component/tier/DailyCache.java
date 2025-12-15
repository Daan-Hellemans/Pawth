package be.kdg.integration3.pawth.config.component.tier;

import org.springframework.cache.concurrent.ConcurrentMapCache;

import java.time.LocalDate;

/** A custom cached map where each record is reset each day */
public class DailyCache extends ConcurrentMapCache {

    private LocalDate lastReset = LocalDate.now();

    public DailyCache(String name) {
        super(name, true);
    }

    @Override
    public ValueWrapper get(Object key) {
        tryResetting();
        return super.get(key);
    }

    @Override
    public void put(Object key, Object value) {
        tryResetting();
        super.put(key, value);
    }

    private synchronized void tryResetting() {
        LocalDate today = LocalDate.now();
        if (!today.equals(lastReset)) {
            clear();
            lastReset = today;
        }
    }

}