package be.kdg.integration3.pawth.domain.database.enums;

public enum AirQuality {

    EXCELLENT(0, 50),
    GOOD(51, 100),
    LIGHTLY_POLLUTED(101, 150),
    MODERATELY_POLLUTED(151, 200),
    HEAVILY_POLLUTED(201, 250),
    SEVERELY_POLLUTED(251, 350),
    EXTREMELY_POLLUTED(351, 500);

    private final int min;
    private final int max;

    AirQuality(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public static AirQuality of(int index) {
        for (AirQuality airQuality : values()) {
            if (index <= airQuality.max) {
                return airQuality;
            }
        }
        return null;
    }

}