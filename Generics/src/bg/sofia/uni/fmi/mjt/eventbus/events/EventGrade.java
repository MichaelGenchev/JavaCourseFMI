package bg.sofia.uni.fmi.mjt.eventbus.events;

import java.time.Instant;

public class EventGrade implements Event<PayloadGrade> {
    private final Instant timestamp;
    private final PayloadGrade payloadGrade;
    private final int priority;
    private final String source;

    public EventGrade(PayloadGrade payloadGrade, int priority, String source, Instant timestamp) {
        this.payloadGrade = payloadGrade;
        this.priority = priority;
        this.source = source;
        this.timestamp = timestamp;
    }

    @Override
    public Instant getTimestamp() {
        return this.timestamp;
    }

    @Override
    public int getPriority() {
        return this.priority;
    }

    @Override
    public String getSource() {
        return this.source;
    }

    @Override
    public PayloadGrade getPayload() {
        return this.payloadGrade;
    }
}
