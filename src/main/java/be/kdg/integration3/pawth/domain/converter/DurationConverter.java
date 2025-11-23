package be.kdg.integration3.pawth.domain.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.math.BigDecimal;
import java.time.Duration;

@Converter(autoApply = true)
public class DurationConverter implements AttributeConverter<Duration, BigDecimal> {

    @Override
    public BigDecimal convertToDatabaseColumn(Duration duration) {
        return duration != null
                ? BigDecimal.valueOf(duration.getSeconds())
                : null;
    }

    @Override
    public Duration convertToEntityAttribute(BigDecimal dbData) {
        return dbData != null
                ? Duration.ofSeconds(dbData.longValue())
                : null;
    }

}