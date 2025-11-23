package be.kdg.integration3.pawth.presentation.viewmodel;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class WalkedRouteViewModel {
    private String startedAt;
    private Long durationSeconds;
    private String note;
    private Boolean isSatisfied;
    private String conditions;
    private Double latitude;
    private Double longitude;
    private List<LegViewModel> legs;

    public String getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(String startedAt) {
        this.startedAt = startedAt;
    }

    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Boolean getIsSatisfied() {
        return isSatisfied;
    }

    public void setIsSatisfied(Boolean satisfied) {
        isSatisfied = satisfied;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public List<LegViewModel> getLegs() {
        return legs;
    }

    public void setLegs(List<LegViewModel> legs) {
        this.legs = legs;
    }
}
