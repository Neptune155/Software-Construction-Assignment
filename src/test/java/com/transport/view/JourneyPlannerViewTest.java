package com.transport.view;

import com.transport.view.DisruptionManagementPanel;
import com.transport.disruption.InMemoryDisruptionService;
import com.transport.model.JourneyOption;
import com.transport.model.Stop;
import com.transport.repository.SampleTransportRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;

class JourneyPlannerViewTest {

    private SampleTransportRepository repository;
    private InMemoryDisruptionService disruptionService;
    private RecordingListener listener;
    private JourneyPlannerView view;

    @BeforeEach
    void setUp() throws Exception {
        Assumptions.assumeFalse(
            GraphicsEnvironment.isHeadless(),
            "JourneyPlannerView tests require a graphical desktop."
        );

        repository = new SampleTransportRepository();
        disruptionService = new InMemoryDisruptionService();
        listener = new RecordingListener();

        view = onEdt(() -> new JourneyPlannerView(
            repository.getAllStops(),
            repository.getAllRoutes(),
            disruptionService,
            listener
        ));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (view != null) {
            onEdt(() -> {
                for (DisruptionManagementPanel panel
                        : findComponents(view.getContentPane(),
                            DisruptionManagementPanel.class)) {
                    panel.dispose();
                }
                view.dispose();
                return null;
            });
        }
    }

    @Test
    void constructor_sampleNetwork_buildsMainNavigationAndSearchForm()
            throws Exception {

        onEdt(() -> {
            assertNotNull(findButton(view, "Plan Your Journey"));
            assertNotNull(findButton(view, "Service Disruptions"));
            assertNotNull(findButton(view, "Search Available Routes"));

            List<JComboBox> stopCombos = findStopCombos(view);
            assertEquals(2, stopCombos.size());
            assertEquals(repository.getAllStops().size(),
                stopCombos.get(0).getItemCount());
            return null;
        });
    }

    @Test
    void searchButton_validSelection_notifiesListener() throws Exception {
        onEdt(() -> {
            List<JComboBox> combos = findStopCombos(view);
            combos.get(0).setSelectedIndex(0);
            combos.get(1).setSelectedIndex(1);

            JToggleButton cheapest = findPreferenceButton(
                view, "Cheapest Journey"
            );
            assertNotNull(cheapest);
            cheapest.doClick();

            findButton(view, "Search Available Routes").doClick();

            assertEquals(repository.getAllStops().get(0), listener.origin);
            assertEquals(repository.getAllStops().get(1), listener.destination);
            assertEquals("Cheapest Journey", listener.preference);
            return null;
        });
    }

    @Test
    void swapButton_twoDifferentStations_swapsSelections() throws Exception {
        onEdt(() -> {
            List<JComboBox> combos = findStopCombos(view);
            Stop first = repository.getAllStops().get(0);
            Stop second = repository.getAllStops().get(1);

            combos.get(0).setSelectedItem(first);
            combos.get(1).setSelectedItem(second);

            findButton(view, "↔").doClick();

            assertEquals(second, combos.get(0).getSelectedItem());
            assertEquals(first, combos.get(1).getSelectedItem());
            return null;
        });
    }

    @Test
    void locationLookupButton_queryEntered_notifiesListener() throws Exception {
        onEdt(() -> {
            JTextField queryField = getField(view, "locationQueryField",
                JTextField.class);
            queryField.setText("KLCC");

            findButton(view, "Find nearest start").doClick();

            assertEquals("KLCC", listener.locationQuery);
            return null;
        });
    }

    @Test
    void showResults_emptyJourneyList_displaysEmptyState() throws Exception {
        onEdt(() -> {
            List<Stop> stops = repository.getAllStops();

            view.showResults(
                stops.get(0),
                stops.get(1),
                List.of(),
                "Fastest Journey"
            );

            JLabel count = getField(view, "resultsCountLabel", JLabel.class);

            assertEquals("0 ROUTES FOUND", count.getText());
            assertNotNull(findLabel(view, "No Journey Available"));
            return null;
        });
    }

    @Test
    void showResults_fourJourneyOptions_displaysTopThreeOnly()
            throws Exception {

        onEdt(() -> {
            List<Stop> stops = repository.getAllStops();
            JourneyOption journey = createTransferJourney();

            view.showResults(
                stops.get(0),
                stops.get(6),
                List.of(journey, journey, journey, journey),
                "Fastest Journey"
            );

            JLabel count = getField(view, "resultsCountLabel", JLabel.class);
            assertEquals("SHOWING TOP 3 OF 4 ROUTES", count.getText());

            return null;
        });
    }

    @Test
    void locationStatusMethods_updateStationAndLookupControls()
            throws Exception {

        onEdt(() -> {
            Stop selected = repository.getAllStops().get(2);

            view.setOriginStation(selected, 2.35, true);

            assertEquals(
                selected,
                findStopCombos(view).get(0).getSelectedItem()
            );

            JLabel status = getField(view, "locationStatusLabel", JLabel.class);
            assertTrue(status.getText().contains(selected.getName()));
            assertTrue(status.getText().contains("previously retrieved location"));

            view.setLocationLookupInProgress(true);

            AbstractButton searching = findButton(view, "Searching...");
            assertNotNull(searching);
            assertFalse(searching.isEnabled());

            view.setLocationLookupInProgress(false);

            AbstractButton ready = findButton(view, "Find nearest start");
            assertNotNull(ready);
            assertTrue(ready.isEnabled());

            view.showLocationLookupMessage("No matching station found.");
            assertEquals("No matching station found.", status.getText());
            return null;
        });
    }

    @Test
    void navigationMethods_searchAndDisruptionScreens_switchWithoutError()
            throws Exception {

        onEdt(() -> {
            view.showDisruptionsScreen();
            view.showSearchScreen();

            assertNotNull(findButton(view, "Plan Your Journey"));
            assertNotNull(findButton(view, "Service Disruptions"));
            return null;
        });
    }

    @Test
    void timelineRail_transferJourney_paintsWithoutError() throws Exception {
        onEdt(() -> {
            List<Stop> stops = repository.getAllStops();

            view.showResults(
                stops.get(0),
                stops.get(6),
                List.of(createTransferJourney()),
                "Fastest Journey"
            );

            Component rail = findComponentBySimpleName(
                view.getContentPane(), "TimelineRail"
            );

            assertNotNull(rail);

            rail.setSize(20, 85);

            BufferedImage image = new BufferedImage(
                20, 85, BufferedImage.TYPE_INT_ARGB
            );

            java.awt.Graphics2D graphics = image.createGraphics();
            try {
                rail.paint(graphics);
            } finally {
                graphics.dispose();
            }

            assertTrue(rail.getPreferredSize().height > 0);
            return null;
        });
    }

    private JourneyOption createTransferJourney() {
        List<com.transport.model.Trip> trips = repository.getAllTrips();
        return new JourneyOption(List.of(trips.get(0), trips.get(1)));
    }

    private static List<JComboBox> findStopCombos(Container root) {
        List<JComboBox> result = new ArrayList<>();

        for (JComboBox combo : findComponents(root, JComboBox.class)) {
            if (combo.getItemCount() > 0
                    && combo.getItemAt(0) instanceof Stop) {
                result.add(combo);
            }
        }

        return result;
    }

    private static JToggleButton findPreferenceButton(
            Container root,
            String preference) {

        for (JToggleButton button : findComponents(root, JToggleButton.class)) {
            if (button.getText() != null
                    && button.getText().contains(preference)) {
                return button;
            }
        }

        return null;
    }

    private static AbstractButton findButton(Container root, String text) {
        for (AbstractButton button : findComponents(root, AbstractButton.class)) {
            if (text.equals(button.getText())) {
                return button;
            }
        }
        return null;
    }

    private static JLabel findLabel(Container root, String text) {
        for (JLabel label : findComponents(root, JLabel.class)) {
            if (text.equals(label.getText())) {
                return label;
            }
        }
        return null;
    }

    private static Component findComponentBySimpleName(
            Container root,
            String simpleName) {

        for (Component component : root.getComponents()) {
            if (component.getClass().getSimpleName().equals(simpleName)) {
                return component;
            }
            if (component instanceof Container child) {
                Component found = findComponentBySimpleName(child, simpleName);
                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    private static <T> T getField(
            Object target,
            String name,
            Class<T> type) throws ReflectiveOperationException {

        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return type.cast(field.get(target));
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

    private static final class RecordingListener
            implements JourneyPlannerView.Listener {

        private Stop origin;
        private Stop destination;
        private String preference;
        private String locationQuery;

        @Override
        public void onSearchRequested(
                Stop origin,
                Stop destination,
                String preference) {
            this.origin = origin;
            this.destination = destination;
            this.preference = preference;
        }

        @Override
        public void onNearestStationRequested(String locationQuery) {
            this.locationQuery = locationQuery;
        }
    }
}
