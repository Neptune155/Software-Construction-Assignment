package com.transport.view;

import com.transport.disruption.Disruption;
import com.transport.disruption.DisruptionService;
import com.transport.model.Route;
import com.transport.repository.SampleTransportRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;

class DisruptionManagementPanelTest {

    private SampleTransportRepository repository;
    private TrackingDisruptionService service;
    private DisruptionManagementPanel panel;

    @BeforeEach
    void setUp() throws Exception {
        repository = new SampleTransportRepository();
        service = new TrackingDisruptionService();

        panel = onEdt(() -> new DisruptionManagementPanel(
            repository.getAllRoutes(),
            service
        ));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (panel != null) {
            onEdt(() -> {
                panel.dispose();
                return null;
            });
        }
    }

    @Test
    void constructor_emptyService_displaysEmptyState() throws Exception {
        onEdt(() -> {
            assertEquals("0 ACTIVE | 0 RESOLVED", summaryText(panel));
            assertNotNull(findLabel(panel, "No disruptions reported yet."));
            assertTrue(findButton(panel, "Report Disruption").isEnabled());
            assertEquals(1, service.observerCount());
            return null;
        });
    }

    @Test
    void observer_reportAndResolve_refreshesSummaryCounts() throws Exception {
        onEdt(() -> {
            Route route = repository.getAllRoutes().get(0);

            Disruption disruption = service.reportDisruption(
                route, "Signal fault", 20
            );

            assertEquals("1 ACTIVE | 0 RESOLVED", summaryText(panel));
            assertNotNull(findButton(panel, "Resolve"));

            assertTrue(service.resolveDisruption(disruption.id()));

            assertEquals("0 ACTIVE | 1 RESOLVED", summaryText(panel));
            assertNull(findButton(panel, "Resolve"));
            return null;
        });
    }

    @Test
    void constructor_existingActiveAndResolvedRecords_displaysBothStatuses()
            throws Exception {

        TrackingDisruptionService seededService =
            new TrackingDisruptionService();

        Route firstRoute = repository.getAllRoutes().get(0);
        Route secondRoute = repository.getAllRoutes().get(1);

        Disruption active = seededService.reportDisruption(
            firstRoute, "Signal fault", 15
        );
        Disruption resolved = seededService.reportDisruption(
            secondRoute, "Track inspection", 5
        );
        seededService.resolveDisruption(resolved.id());

        onEdt(() -> {
            panel.dispose();
            panel = new DisruptionManagementPanel(
                repository.getAllRoutes(),
                seededService
            );

            assertEquals("1 ACTIVE | 1 RESOLVED", summaryText(panel));
            assertNotNull(findTextArea(panel, "Signal fault"));
            assertNotNull(findTextArea(panel, "Track inspection"));
            assertEquals(1, findButtons(panel, "Resolve").size());
            return null;
        });
    }

    @Test
    void constructor_emptyRouteList_disablesReportButton() throws Exception {
        TrackingDisruptionService emptyService =
            new TrackingDisruptionService();

        onEdt(() -> {
            panel.dispose();
            panel = new DisruptionManagementPanel(List.of(), emptyService);

            assertFalse(findButton(panel, "Report Disruption").isEnabled());
            return null;
        });
    }

    @Test
    void dispose_afterUnsubscribe_doesNotRefreshPanel() throws Exception {
        onEdt(() -> {
            assertEquals(1, service.observerCount());

            panel.dispose();

            assertEquals(0, service.observerCount());

            service.reportDisruption(
                repository.getAllRoutes().get(0),
                "Reported after panel disposal",
                10
            );

            assertEquals("0 ACTIVE | 0 RESOLVED", summaryText(panel));
            return null;
        });
    }

    @Test
    void constructor_nullRoutes_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            assertThrows(
                NullPointerException.class,
                () -> new DisruptionManagementPanel(null, service)
            );
            return null;
        });
    }

    @Test
    void constructor_nullService_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            assertThrows(
                NullPointerException.class,
                () -> new DisruptionManagementPanel(
                    repository.getAllRoutes(), null
                )
            );
            return null;
        });
    }

    private static String summaryText(Container root) {
        JLabel label = findLabel(root, "0 ACTIVE | 0 RESOLVED");
        if (label != null) {
            return label.getText();
        }

        for (JLabel candidate : findLabels(root)) {
            if (candidate.getText() != null
                    && candidate.getText().matches("\\d+ ACTIVE \\| \\d+ RESOLVED")) {
                return candidate.getText();
            }
        }

        return null;
    }

    private static JLabel findLabel(Container root, String text) {
        for (JLabel label : findLabels(root)) {
            if (text.equals(label.getText())) {
                return label;
            }
        }
        return null;
    }

    private static List<JLabel> findLabels(Container root) {
        return findComponents(root, JLabel.class);
    }

    private static javax.swing.JTextArea findTextArea(
            Container root,
            String text) {

        for (javax.swing.JTextArea area
                : findComponents(root, javax.swing.JTextArea.class)) {
            if (text.equals(area.getText())) {
                return area;
            }
        }

        return null;
    }

    private static AbstractButton findButton(Container root, String text) {
        List<AbstractButton> matches = findButtons(root, text);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private static List<AbstractButton> findButtons(
            Container root,
            String text) {

        List<AbstractButton> matches = new ArrayList<>();

        for (AbstractButton button : findComponents(root, AbstractButton.class)) {
            if (text.equals(button.getText())) {
                matches.add(button);
            }
        }

        return matches;
    }

    private static <T extends Component> List<T> findComponents(
            Container root,
            Class<T> type) {

        List<T> matches = new ArrayList<>();

        for (Component component : root.getComponents()) {
            if (type.isInstance(component)) {
                matches.add(type.cast(component));
            }
            if (component instanceof Container child) {
                matches.addAll(findComponents(child, type));
            }
        }

        return matches;
    }

    private static <T> T onEdt(Callable<T> action) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            return action.call();
        }

        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static final class TrackingDisruptionService
            implements DisruptionService {

        private final List<Disruption> disruptions = new ArrayList<>();
        private final List<com.transport.disruption.DisruptionObserver> observers =
            new ArrayList<>();
        private int nextId = 1;

        @Override
        public Disruption reportDisruption(
                Route route,
                String description,
                int delayMinutes) {

            Disruption disruption = new Disruption(
                String.format("D-%03d", nextId++),
                route.getRouteId(),
                route.getName(),
                description,
                delayMinutes,
                true
            );

            disruptions.add(disruption);
            notifyObservers(disruption);
            return disruption;
        }

        @Override
        public List<Disruption> getDisruptions() {
            return List.copyOf(disruptions);
        }

        @Override
        public boolean resolveDisruption(String id) {
            for (int i = 0; i < disruptions.size(); i++) {
                Disruption current = disruptions.get(i);

                if (current.id().equals(id) && current.active()) {
                    Disruption resolved = current.resolved();
                    disruptions.set(i, resolved);
                    notifyObservers(resolved);
                    return true;
                }
            }
            return false;
        }

        @Override
        public void subscribe(
                com.transport.disruption.DisruptionObserver observer) {
            if (!observers.contains(observer)) {
                observers.add(observer);
            }
        }

        @Override
        public void unsubscribe(
                com.transport.disruption.DisruptionObserver observer) {
            observers.remove(observer);
        }

        private int observerCount() {
            return observers.size();
        }

        private void notifyObservers(Disruption disruption) {
            for (com.transport.disruption.DisruptionObserver observer
                    : List.copyOf(observers)) {
                observer.onDisruptionChanged(disruption);
            }
        }
    }
}
