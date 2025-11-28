package be.kdg.integration3.pawth.domain.dtos;

public class WalkConditionCountDto {
    private String condition;
    private int count;

    public WalkConditionCountDto(String condition, Number count) {
        this.condition = condition;
        this.count = (count != null) ? count.intValue() : 0;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
