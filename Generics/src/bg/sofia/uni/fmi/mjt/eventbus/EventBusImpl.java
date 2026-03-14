package bg.sofia.uni.fmi.mjt.eventbus;

import bg.sofia.uni.fmi.mjt.eventbus.events.Event;
import bg.sofia.uni.fmi.mjt.eventbus.exception.MissingSubscriptionException;
import bg.sofia.uni.fmi.mjt.eventbus.subscribers.Subscriber;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collection;


import java.time.Instant;

public class EventBusImpl implements  EventBus {

    private final Map<Class<? extends Event<?>>, List<Subscriber<?>>> eventSubscribers = new HashMap<>();
    private final TreeMap<Instant, List<Event<?>>> eventLogs = new TreeMap<>();

    @Override
    public <T extends Event<?>> void subscribe(Class<T> eventType, Subscriber<? super T> subscriber) {
        if (eventType == null || subscriber == null) {
            throw new IllegalArgumentException("Argument is null");
        }

        List<Subscriber<? extends Event<?>>> subscribersForType =
            this.eventSubscribers.computeIfAbsent(eventType, k -> new ArrayList<>());

        if (!subscribersForType.contains(subscriber)) {
            subscribersForType.add(subscriber);
        }
    }

    @Override
    public <T extends Event<?>> void unsubscribe(Class<T> eventType, Subscriber<? super T> subscriber) throws MissingSubscriptionException {
        if (eventType == null || subscriber == null) {
            throw new IllegalArgumentException("Argument is null");
        }

        List<Subscriber<?>> subscribers = this.eventSubscribers.get(eventType);
        if (subscribers == null) {
            throw new MissingSubscriptionException("No subscribers for this event type");
        }

        boolean success = subscribers.remove(subscriber);
        if (!success) {
            throw new MissingSubscriptionException("Subscriber not present in the event type subscribers list");
        }
    }

    @Override
    public <T extends Event<?>> void publish(T event) {
        if (event == null) {
            throw new IllegalArgumentException("Event is null");
        }

        List<Subscriber<T>> subscribers = (List<Subscriber<T>>) (List<?>) this.eventSubscribers.get(event.getClass());
        if (subscribers == null) {
            throw new IllegalArgumentException("Event does not have subscribers");
        }

        for (Subscriber<T>  s : subscribers) {
            s.onEvent(event);
        }

        // store log
        this.eventLogs.computeIfAbsent(event.getTimestamp(), k -> new ArrayList<>()).add(event);
    }

    @Override
    public void clear() {
        this.eventSubscribers.clear();
        this.eventLogs.clear();
    }

    @Override
    public Collection<? extends Event<?>> getEventLogs(Class<? extends Event<?>> eventType, Instant from, Instant to) {
        if (eventType == null || from == null || to == null) {
            throw new IllegalArgumentException("Null arguments");
        }
        List<Event<?>> result = new ArrayList<>();

        for (Map.Entry<Instant, List<Event<?>>> entry : eventLogs.subMap(from, true, to, false).entrySet()) {
            for (Event<?> event : entry.getValue()) {
                if (event.getClass() != eventType) {
                    continue;
                }
                result.add(event);
            }
        }

        return List.copyOf(result);
    }

    @Override
    public <T extends Event<?>> Collection<Subscriber<?>> getSubscribersForEvent(Class<T> eventType) {
        if (eventType == null) {
            throw new IllegalArgumentException("event type is null");
        }

        List<Subscriber<? extends Event<?>>> subscribers = this.eventSubscribers.get(eventType);
        if (subscribers == null) {
            return List.of();
        }

        return List.copyOf(subscribers);
    }
}
