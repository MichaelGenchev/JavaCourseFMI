package bg.sofia.uni.fmi.mjt.eventbus.events;

public class PayloadGrade implements Payload<Integer> {
    private final Integer grade;

    public PayloadGrade(Integer grade) {
        if (grade == 0) {
            throw new IllegalArgumentException("Grade cannot be 0");
        }
        this.grade = grade;
    }
    @Override
    public int getSize() {
        return Integer.SIZE;
    }

    @Override
    public Integer getPayload() {
        return this.grade;
    }
}
