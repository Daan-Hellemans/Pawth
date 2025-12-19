package be.kdg.integration3.pawth.presentation.viewmodel.route;

public class WalkSummary {
    public Long walkId;
    public Double totalDistanceM;
    public Long durationS;
    public Double avgSpeedKmh;

    public WalkSummary(Long walkId, Double totalDistanceM, Long durationS, Double avgSpeedKmh) {
        this.walkId = walkId;
        this.totalDistanceM = totalDistanceM;
        this.durationS = durationS;
        this.avgSpeedKmh = avgSpeedKmh;
    }

    public Long getWalkId() {
        return walkId;
    }

    public void setWalkId(Long walkId) {
        this.walkId = walkId;
    }

    public Double getTotalDistanceM() {
        return totalDistanceM;
    }

    public void setTotalDistanceM(Double totalDistanceM) {
        this.totalDistanceM = totalDistanceM;
    }

    public Long getDurationS() {
        return durationS;
    }

    public void setDurationS(Long durationS) {
        this.durationS = durationS;
    }

    public Double getAvgSpeedKmh() {
        return avgSpeedKmh;
    }

    public void setAvgSpeedKmh(Double avgSpeedKmh) {
        this.avgSpeedKmh = avgSpeedKmh;
    }
}

