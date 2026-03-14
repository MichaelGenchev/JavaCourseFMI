package bg.sofia.uni.fmi.mjt.eventbus.events;

public class PayloadOrder implements Payload<String> {
    private final String orderId;

    public PayloadOrder(String orderId) {
        this.orderId = orderId;
    }


    @Override
    public int getSize() {
        return this.orderId.getBytes().length;
    }

    @Override
    public String getPayload() {
        return this.orderId;
    }
}
