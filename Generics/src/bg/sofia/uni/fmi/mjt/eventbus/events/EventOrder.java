package bg.sofia.uni.fmi.mjt.eventbus.events;

import java.time.Instant;

public class EventOrder implements Event<PayloadOrder> {
    private final Instant timestamp;
    private final PayloadOrder payloadOrder;
    private final int priority;
    private final String source;

    public EventOrder(PayloadOrder payloadOrder, int priority, String source, Instant timestamp) {
        this.payloadOrder = payloadOrder;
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
    public PayloadOrder getPayload() {
        return this.payloadOrder;
    }
}
