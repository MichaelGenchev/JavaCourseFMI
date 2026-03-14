package bg.sofia.uni.fmi.mjt.eventbus;

import bg.sofia.uni.fmi.mjt.eventbus.events.Event;
import bg.sofia.uni.fmi.mjt.eventbus.events.EventGrade;
import bg.sofia.uni.fmi.mjt.eventbus.events.EventOrder;
import bg.sofia.uni.fmi.mjt.eventbus.events.PayloadGrade;
import bg.sofia.uni.fmi.mjt.eventbus.events.PayloadOrder;
import bg.sofia.uni.fmi.mjt.eventbus.exception.MissingSubscriptionException;
import bg.sofia.uni.fmi.mjt.eventbus.subscribers.DeferredEventSubscriber;
import bg.sofia.uni.fmi.mjt.eventbus.subscribers.Subscriber;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

public class Main {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("--- EventBus manual tests ---");

        testPublishAndReceive();
        testDeferredSubscriberSorting();
        testSubscribeDuplicate();
        testUnsubscribeMissing();
        testEventLogsFilterAndRange();
        testReturnedCollectionsAreUnmodifiable();
        testClear();

        System.out.println();
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }

    private static void testPublishAndReceive() {
        EventBus bus = new EventBusImpl();
        CollectingSubscriber<EventGrade> gradeSub = new CollectingSubscriber<>();

        bus.subscribe(EventGrade.class, gradeSub);

        EventGrade gradeEvent = new EventGrade(new PayloadGrade(6), 1, "grade-service",
            Instant.parse("2026-03-14T10:00:00Z"));

        bus.publish(gradeEvent);

        assertTrue("publish delivers event to subscriber", gradeSub.receivedCount() == 1);
        assertTrue("publish delivers the same event instance", gradeSub.getReceived().get(0) == gradeEvent);
    }

    private static void testDeferredSubscriberSorting() {
        EventBus bus = new EventBusImpl();
        DeferredEventSubscriber<EventGrade> deferred = new DeferredEventSubscriber<>();

        bus.subscribe(EventGrade.class, deferred);

        EventGrade e1 = new EventGrade(new PayloadGrade(4), 3, "grades", Instant.parse("2026-03-14T10:02:00Z"));
        EventGrade e2 = new EventGrade(new PayloadGrade(5), 1, "grades", Instant.parse("2026-03-14T10:03:00Z"));
        EventGrade e3 = new EventGrade(new PayloadGrade(6), 1, "grades", Instant.parse("2026-03-14T10:01:00Z"));

        bus.publish(e1);
        bus.publish(e2);
        bus.publish(e3);

        List<EventGrade> sorted = new ArrayList<>();
        Iterator<EventGrade> it = deferred.iterator();
        while (it.hasNext()) {
            sorted.add(it.next());
        }

        boolean sizeOk = sorted.size() == 3;
        boolean orderOk = sizeOk
            && sorted.get(0) == e3
            && sorted.get(1) == e2
            && sorted.get(2) == e1;

        assertTrue("deferred iterator sorts by priority and timestamp", orderOk);
    }

    private static void testSubscribeDuplicate() {
        EventBus bus = new EventBusImpl();
        CollectingSubscriber<EventGrade> sub = new CollectingSubscriber<>();

        bus.subscribe(EventGrade.class, sub);
        bus.subscribe(EventGrade.class, sub);

        Collection<Subscriber<?>> subscribers = bus.getSubscribersForEvent(EventGrade.class);
        assertTrue("duplicate subscribe should not add duplicate subscriber", subscribers.size() == 1);
    }

    private static void testUnsubscribeMissing() {
        EventBus bus = new EventBusImpl();
        CollectingSubscriber<EventGrade> sub = new CollectingSubscriber<>();
        CollectingSubscriber<EventGrade> subTwo = new CollectingSubscriber<>();

        bus.subscribe(EventGrade.class, sub);
        boolean thrown = false;
        try {
            bus.unsubscribe(EventGrade.class, subTwo);
        } catch (MissingSubscriptionException e) {
            thrown = true;
        } catch (Exception e) {
            thrown = false;
        }

        assertTrue("unsubscribe missing subscriber throws MissingSubscriptionException", thrown);
    }

    private static void testEventLogsFilterAndRange() {
        EventBus bus = new EventBusImpl();
        bus.subscribe(EventGrade.class, new CollectingSubscriber<EventGrade>());
        bus.subscribe(EventOrder.class, new CollectingSubscriber<EventOrder>());

        Instant t1 = Instant.parse("2026-03-14T10:00:00Z");
        Instant t2 = Instant.parse("2026-03-14T10:05:00Z");
        Instant t3 = Instant.parse("2026-03-14T10:10:00Z");
        Instant t4 = Instant.parse("2026-03-14T10:07:00Z");

        EventGrade grade1 = new EventGrade(new PayloadGrade(3), 2, "grades", t1);
        EventOrder order1 = new EventOrder(new PayloadOrder("ORD-1"), 2, "orders", t2);
        EventGrade grade2 = new EventGrade(new PayloadGrade(6), 1, "grades", t3);

        bus.publish(grade1);
        bus.publish(order1);
        bus.publish(grade2);

        Collection<? extends Event<?>> logs = bus.getEventLogs(EventGrade.class, t1, t4);

        boolean hasOnlyGrades = true;
        int count = 0;
        for (Event<?> e : logs) {
            count++;
            if (!(e instanceof EventGrade)) {
                hasOnlyGrades = false;
            }
            boolean inRange = !e.getTimestamp().isBefore(t1) && e.getTimestamp().isBefore(t4);
            if (!inRange) {
                hasOnlyGrades = false;
            }
        }

        assertTrue("event logs are filtered by type and [from, to)", hasOnlyGrades && count == 1);
    }

    private static void testReturnedCollectionsAreUnmodifiable() {
        EventBus bus = new EventBusImpl();
        CollectingSubscriber<EventGrade> sub = new CollectingSubscriber<>();
        bus.subscribe(EventGrade.class, sub);

        EventGrade event = new EventGrade(new PayloadGrade(5), 1, "grades", Instant.parse("2026-03-14T10:00:00Z"));
        bus.publish(event);

        Collection<Subscriber<?>> subscribers = bus.getSubscribersForEvent(EventGrade.class);
        boolean subscribersUnmodifiable = false;
        try {
            subscribers.add(sub);
        } catch (UnsupportedOperationException e) {
            subscribersUnmodifiable = true;
        }

        Collection<? extends Event<?>> logs = bus.getEventLogs(EventGrade.class,
            Instant.parse("2026-03-14T09:59:00Z"),
            Instant.parse("2026-03-14T10:01:00Z"));
        boolean logsUnmodifiable = false;
        try {
            @SuppressWarnings("unchecked")
            Collection<Event<?>> mutableView = (Collection<Event<?>>) logs;
            mutableView.clear();
        } catch (UnsupportedOperationException e) {
            logsUnmodifiable = true;
        }

        assertTrue("getSubscribersForEvent returns unmodifiable collection", subscribersUnmodifiable);
        assertTrue("getEventLogs returns unmodifiable collection", logsUnmodifiable);
    }

    private static void testClear() {
        EventBus bus = new EventBusImpl();
        CollectingSubscriber<EventGrade> sub = new CollectingSubscriber<>();
        bus.subscribe(EventGrade.class, sub);

        bus.publish(new EventGrade(new PayloadGrade(6), 1, "grades", Instant.parse("2026-03-14T10:00:00Z")));
        bus.clear();

        Collection<Subscriber<?>> subscribersAfterClear;
        boolean subscribersEmpty;
        try {
            subscribersAfterClear = bus.getSubscribersForEvent(EventGrade.class);
            subscribersEmpty = subscribersAfterClear.isEmpty();
        } catch (Exception e) {
            subscribersEmpty = false;
        }

        Collection<? extends Event<?>> logsAfterClear = bus.getEventLogs(EventGrade.class,
            Instant.parse("2026-03-14T09:00:00Z"), Instant.parse("2026-03-14T11:00:00Z"));

        assertTrue("clear removes all subscribers", subscribersEmpty);
        assertTrue("clear removes all event logs", logsAfterClear.isEmpty());
    }

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }

    private static class CollectingSubscriber<T extends Event<?>> implements Subscriber<T> {
        private final List<T> received = new ArrayList<>();

        @Override
        public void onEvent(T event) {
            if (event == null) {
                throw new IllegalArgumentException("event is null");
            }
            received.add(event);
        }

        public int receivedCount() {
            return received.size();
        }

        public List<T> getReceived() {
            return received;
        }
    }
}
