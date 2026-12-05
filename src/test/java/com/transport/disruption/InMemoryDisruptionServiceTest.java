package com.transport.disruption;

import com.transport.model.Route;
import com.transport.model.Stop;
import com.transport.model.TransportMode;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDisruptionServiceTest {

    private Route createRoute() {

        Stop first = new Stop(
            "DS1", "Test Station 1", 3.10, 101.60, true
        );

        Stop second = new Stop(
            "DS2", "Test Station 2", 3.20, 101.70, true
        );

        return new Route(
            "DR1",
            "Test LRT Line",
            TransportMode.LRT,
            List.of(first, second)
        );
    }

    @Test
    void reportDisruption_subscribedObservers_notifiesObservers() {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        List<Disruption> received = new ArrayList<>();

        service.subscribe(received::add);

        Disruption result = service.reportDisruption(
            createRoute(),
            "Signal fault",
            15
        );

        assertAll(
            () -> assertEquals("D-001", result.id()),
            () -> assertTrue(result.active()),
            () -> assertEquals(15, result.delayMinutes()),
            () -> assertEquals(1, received.size()),
            () -> assertEquals(result, received.get(0))
        );
    }

    @Test
    void unsubscribe_afterRemoval_stopsNotifications() {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        AtomicInteger notifications = new AtomicInteger();

        DisruptionObserver observer =
            disruption -> notifications.incrementAndGet();

        service.subscribe(observer);
        service.unsubscribe(observer);

        service.reportDisruption(
            createRoute(),
            "Signal fault",
            10
        );

        assertEquals(0, notifications.get());
    }

    @Test
    void resolveDisruption_activeRecord_notifiesObserversWithResolvedState() {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        List<Disruption> received = new ArrayList<>();

        service.subscribe(received::add);

        Disruption disruption = service.reportDisruption(
            createRoute(),
            "Train delay",
            20
        );

        boolean resolved =
            service.resolveDisruption(disruption.id());

        assertAll(
            () -> assertTrue(resolved),
            () -> assertEquals(2, received.size()),
            () -> assertTrue(received.get(0).active()),
            () -> assertFalse(received.get(1).active()),
            () -> assertFalse(
                service.getDisruptions().get(0).active()
            )
        );
    }

    @Test
    void subscribe_duplicateObserver_notifiesOnlyOnce() {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        AtomicInteger notifications = new AtomicInteger();

        DisruptionObserver observer =
            disruption -> notifications.incrementAndGet();

        service.subscribe(observer);
        service.subscribe(observer);

        service.reportDisruption(
            createRoute(),
            "Signal fault",
            10
        );

        assertEquals(1, notifications.get());
    }

    @Test
    void notifyObservers_oneListenerFails_otherListenersStillReceiveEvent() {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        AtomicInteger successfulNotifications =
            new AtomicInteger();

        service.subscribe(disruption -> {
            throw new IllegalStateException("Test listener failure");
        });

        service.subscribe(
            disruption -> successfulNotifications.incrementAndGet()
        );

        assertDoesNotThrow(() ->
            service.reportDisruption(
                createRoute(),
                "Signal fault",
                10
            )
        );

        assertEquals(1, successfulNotifications.get());
    }

    @Test
    void getDisruptions_returnedSnapshot_rejectsModification() {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        service.reportDisruption(
            createRoute(),
            "Signal fault",
            10
        );

        List<Disruption> snapshot = service.getDisruptions();

        assertThrows(
            UnsupportedOperationException.class,
            () -> snapshot.clear()
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 241})
    void reportDisruption_invalidDelay_rejectsOutOfRangeValues(
            int delay) {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.reportDisruption(
                createRoute(),
                "Signal fault",
                delay
            )
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void reportDisruption_invalidDescription_rejectsBlankText(
            String description) {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.reportDisruption(
                createRoute(),
                description,
                10
            )
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"D-999"})
    void resolveDisruption_invalidId_returnsFalse(String id) {

        InMemoryDisruptionService service =
            new InMemoryDisruptionService();

        assertFalse(service.resolveDisruption(id));
    }
}