
package com.transport.view;

import com.transport.model.JourneyOption;
import com.transport.model.Stop;
import com.transport.model.Trip;
import com.transport.model.Route;
import com.transport.disruption.DisruptionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class JourneyPlannerView extends JFrame {

    // ==========================================
    // COLOUR THEME
    // ==========================================

    private static final Color NAVY = new Color(29, 38, 65);
    private static final Color BLUE = new Color(66, 105, 225);
    private static final Color BACKGROUND = new Color(244, 247, 252);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(38, 48, 68);
    private static final Color MUTED = new Color(125, 137, 157);
    private static final Color BORDER = new Color(225, 231, 240);
    private static final Color GREEN = new Color(34, 160, 115);
    private static final Color LIGHT_BLUE = new Color(237, 242, 255);
    private static final Color LIGHT_GREEN = new Color(231, 248, 240);
    private static final Color LIGHT_PURPLE = new Color(243, 238, 255);
    private static final Color LIGHT_ORANGE = new Color(255, 244, 229);

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private static final String SEARCH = "SEARCH";
    private static final String RESULTS = "RESULTS";
    private static final String DISRUPTIONS = "DISRUPTIONS";

    // ==========================================
    // COMPONENT VARIABLES
    // ==========================================

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pageContainer = new JPanel(cardLayout);

    private JComboBox<Stop> originCombo;
    private JComboBox<Stop> destinationCombo;
    private JComboBox<String> preferenceCombo;
    private JTextField locationQueryField;
    private JButton locationLookupButton;
    private JLabel locationStatusLabel;

    private JPanel resultCardsPanel;

    private JLabel resultsRouteLabel;
    private JLabel resultsDescriptionLabel;
    private JLabel resultsCountLabel;

    private final Listener listener;
    private final DisruptionManagementPanel disruptionPanel;
    private JButton journeyMenuButton;
    private JButton disruptionMenuButton;

    // ==========================================
    // LISTENER
    // ==========================================

    public interface Listener {

        void onSearchRequested(
                Stop origin,
                Stop destination,
                String preference
        );

        void onNearestStationRequested(String locationQuery);
    }

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public JourneyPlannerView(
            List<Stop> stops,
            List<Route> routes,
            DisruptionService disruptionService,
            Listener listener) {

        super("Smart Public Transport Journey Planner");

        this.listener = Objects.requireNonNull(listener);
        this.disruptionPanel = new DisruptionManagementPanel(
            routes,
            disruptionService
        );

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        pageContainer.setBackground(BACKGROUND);

        pageContainer.add(createSearchPage(stops), SEARCH);
        pageContainer.add(createResultsPage(), RESULTS);
        pageContainer.add(disruptionPanel, DISRUPTIONS);

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.add(createSidebar(), BorderLayout.WEST);
        mainPanel.add(pageContainer, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // Remove the disruption observer when the application window closes.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                disruptionPanel.dispose();
            }
        });
    }

    // ==========================================
    // SIDEBAR
    // ==========================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(235, 0));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(NAVY);
        top.setBorder(new EmptyBorder(35, 25, 20, 25));

        JLabel brand = new JLabel("SMART TRANSIT");

        brand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brand.setForeground(WHITE);

        JLabel subtitle = new JLabel("JOURNEY PLANNER");

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(new Color(170, 185, 215));

        top.add(brand);
        top.add(Box.createVerticalStrut(5));
        top.add(subtitle);

        top.add(Box.createVerticalStrut(55));

        JLabel menuTitle = new JLabel("MAIN MENU");

        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuTitle.setForeground(new Color(150, 165, 195));

        top.add(menuTitle);
        top.add(Box.createVerticalStrut(18));

        journeyMenuButton = createSidebarMenuButton("Plan Your Journey");
        disruptionMenuButton = createSidebarMenuButton("Service Disruptions");

        journeyMenuButton.addActionListener(
            e -> showSearchScreen()
        );

        disruptionMenuButton.addActionListener(
            e -> showDisruptionsScreen()
        );

        top.add(journeyMenuButton);
        top.add(Box.createVerticalStrut(8));
        top.add(disruptionMenuButton);

        updateSidebarSelection(SEARCH);

        JPanel bottom = new JPanel();

        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(NAVY);
        bottom.setBorder(new EmptyBorder(20, 25, 30, 25));

        JLabel demoLabel = new JLabel("DEMO VERSION");

        demoLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        demoLabel.setForeground(new Color(170, 185, 215));

        JLabel locationLabel = new JLabel("Kuala Lumpur Network");

        locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        locationLabel.setForeground(WHITE);

        bottom.add(demoLabel);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(locationLabel);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    // Creates a sidebar navigation button matching the existing theme.
    private JButton createSidebarMenuButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(WHITE);
        button.setBackground(NAVY);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(13, 10, 13, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(185, 44));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        return button;
    }

    // Highlights the currently selected sidebar destination.
    private void updateSidebarSelection(String screen) {

        boolean journeySelected = !DISRUPTIONS.equals(screen);

        journeyMenuButton.setBackground(journeySelected ? BLUE : NAVY);
        disruptionMenuButton.setBackground(journeySelected ? NAVY : BLUE);

        journeyMenuButton.setFont(
            new Font("Segoe UI", journeySelected ? Font.BOLD : Font.PLAIN, 13)
        );

        disruptionMenuButton.setFont(
            new Font("Segoe UI", journeySelected ? Font.PLAIN : Font.BOLD, 13)
        );
    }

    // ==========================================
    // SCREEN 1: JOURNEY SEARCH
    // ==========================================

    private JPanel createSearchPage(List<Stop> stops) {

        JPanel page = new JPanel(
            new BorderLayout(0, 25)
        );

        page.setBackground(BACKGROUND);

        page.setBorder(
            new EmptyBorder(40, 40, 40, 40)
        );

        // ======================================
        // PAGE HEADER
        // ======================================

        JPanel header = createHeader(
            "Plan Your Journey",
            "Find the best public transport route for your trip."
        );

        page.add(header, BorderLayout.NORTH);

        // ======================================
        // MAIN FORM CARD
        // ======================================

        JPanel formCard = new JPanel();

        formCard.setLayout(
            new BoxLayout(formCard, BoxLayout.Y_AXIS)
        );

        formCard.setBackground(WHITE);

        formCard.setBorder(
            new javax.swing.border.CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(32, 35, 30, 35)
            )
        );

        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        formCard.setMaximumSize(
            new Dimension(850, 630)
        );

        // ======================================
        // FORM HEADING
        // ======================================

        JLabel eyebrow = new JLabel(
            "SMART TRANSIT PLANNER"
        );

        eyebrow.setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        eyebrow.setForeground(BLUE);

        JLabel formTitle = new JLabel(
            "Where would you like to go?"
        );

        formTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 23)
        );

        formTitle.setForeground(TEXT);

        JLabel formSubtitle = new JLabel(
            "Enter your travel details to discover available routes."
        );

        formSubtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        formSubtitle.setForeground(MUTED);

        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.add(eyebrow);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formTitle);
        formCard.add(Box.createVerticalStrut(7));
        formCard.add(formSubtitle);

        formCard.add(
            Box.createVerticalStrut(32)
        );

        // ======================================
        // STATION SELECTION
        // ======================================

        originCombo = new JComboBox<>(
            stops.toArray(new Stop[0])
        );

        destinationCombo = new JComboBox<>(
            stops.toArray(new Stop[0])
        );

        styleCombo(originCombo);
        styleCombo(destinationCombo);

        originCombo.setPreferredSize(
            new Dimension(320, 50)
        );

        destinationCombo.setPreferredSize(
            new Dimension(320, 50)
        );

        // Station input fields
        JPanel originField = createField(
            "FROM STATION",
            originCombo
        );

        JPanel destinationField = createField(
            "TO STATION",
            destinationCombo
        );

        // Swap stations button
        JButton swapButton = new JButton("↔");

        swapButton.setFont(
            new Font("Segoe UI Symbol", Font.BOLD, 20)
        );

        swapButton.setForeground(BLUE);
        swapButton.setBackground(LIGHT_BLUE);
        swapButton.setOpaque(true);
        swapButton.setFocusPainted(false);

        swapButton.setBorder(
            new LineBorder(BORDER, 1, true)
        );

        swapButton.setPreferredSize(
            new Dimension(48, 48)
        );

        swapButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        swapButton.setToolTipText(
            "Swap starting and destination stations"
        );

        // Swap selected stations
        swapButton.addActionListener(e -> {

            Stop selectedOrigin =
                (Stop) originCombo.getSelectedItem();

            Stop selectedDestination =
                (Stop) destinationCombo.getSelectedItem();

            if (selectedOrigin != null
                    && selectedDestination != null) {

                originCombo.setSelectedItem(selectedDestination);
                destinationCombo.setSelectedItem(selectedOrigin);
            }
        });

        // Arrange station fields and swap button
        JPanel stationRow = new JPanel(
            new GridBagLayout()
        );

        stationRow.setBackground(WHITE);

        stationRow.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        stationRow.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 75)
        );

        GridBagConstraints originGbc =
            new GridBagConstraints();

        originGbc.gridx = 0;
        originGbc.gridy = 0;
        originGbc.weightx = 1.0;
        originGbc.fill = GridBagConstraints.HORIZONTAL;
        originGbc.insets = new Insets(0, 0, 0, 8);

        stationRow.add(originField, originGbc);

        GridBagConstraints swapGbc =
            new GridBagConstraints();

        swapGbc.gridx = 1;
        swapGbc.gridy = 0;
        swapGbc.weightx = 0;
        swapGbc.fill = GridBagConstraints.NONE;
        swapGbc.anchor = GridBagConstraints.CENTER;
        swapGbc.insets = new Insets(0, 4, 0, 4);

        stationRow.add(swapButton, swapGbc);

        GridBagConstraints destinationGbc =
            new GridBagConstraints();

        destinationGbc.gridx = 2;
        destinationGbc.gridy = 0;
        destinationGbc.weightx = 1.0;
        destinationGbc.fill = GridBagConstraints.HORIZONTAL;
        destinationGbc.insets = new Insets(0, 8, 0, 0);

        stationRow.add(destinationField, destinationGbc);

        formCard.add(stationRow);

        // Optional address lookup: geocode the address and select the
        // closest station from the application's central Kuala Lumpur demo network.
        locationQueryField = new JTextField();
        locationQueryField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        locationQueryField.setForeground(TEXT);
        locationQueryField.setBorder(new LineBorder(BORDER, 1));
        locationQueryField.setPreferredSize(new Dimension(280, 44));

        locationLookupButton = createButton("Find nearest start");
        locationLookupButton.setBorder(new EmptyBorder(12, 16, 12, 16));
        locationLookupButton.addActionListener(event ->
            listener.onNearestStationRequested(locationQueryField.getText())
        );

        JPanel locationLookupRow = new JPanel(
            new BorderLayout(10, 0)
        );
        locationLookupRow.setBackground(WHITE);
        locationLookupRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        locationLookupRow.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 68)
        );
        locationLookupRow.add(
            createField("OPTIONAL ADDRESS OR LANDMARK", locationQueryField),
            BorderLayout.CENTER
        );
        locationLookupRow.add(
            locationLookupButton,
            BorderLayout.EAST
        );

        locationStatusLabel = new JLabel(
            "OpenStreetMap Nominatim lookup • closest demo station by straight-line distance."
        );
        locationStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        locationStatusLabel.setForeground(MUTED);
        locationStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.add(Box.createVerticalStrut(18));
        formCard.add(locationLookupRow);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(locationStatusLabel);

        formCard.add(
            Box.createVerticalStrut(22)
        );
        // ======================================
        // JOURNEY PREFERENCE
        // ======================================

        // Keep the existing combo box as an internal
        // selection holder for the search functionality.
        preferenceCombo = new JComboBox<>(
            new String[] {
                "Fastest Journey",
                "Cheapest Journey",
                "Fewest Transfers",
                "Step-Free Access"
            }
        );

        preferenceCombo.setSelectedIndex(0);

        String[] preferenceNames = {
            "Fastest Journey",
            "Cheapest Journey",
            "Fewest Transfers",
            "Step-Free Access"
        };

        String[] preferenceDescriptions = {
            "Shortest travel time",
            "Lowest ticket fare",
            "Fewer route changes",
            "Accessible journeys"
        };

        // Preference section
        JPanel preferenceField = new JPanel();

        preferenceField.setLayout(
            new BoxLayout(preferenceField, BoxLayout.Y_AXIS)
        );

        preferenceField.setBackground(WHITE);

        preferenceField.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        preferenceField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 110)
        );

        // Section title
        JLabel preferenceTitle = new JLabel(
            "JOURNEY PREFERENCE"
        );

        preferenceTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        preferenceTitle.setForeground(MUTED);

        preferenceField.add(preferenceTitle);

        preferenceField.add(
            Box.createVerticalStrut(12)
        );

        // Four preference cards
        JPanel preferenceCards = new JPanel(
            new GridLayout(1, 4, 12, 0)
        );

        preferenceCards.setBackground(WHITE);

        preferenceCards.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        preferenceCards.setPreferredSize(
            new Dimension(800, 78)
        );

        preferenceCards.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 78)
        );

        ButtonGroup preferenceGroup = new ButtonGroup();

        JToggleButton[] preferenceButtons =
            new JToggleButton[preferenceNames.length];

        for (int i = 0; i < preferenceNames.length; i++) {

            final int index = i;

            JToggleButton option = new JToggleButton(
                "<html><div style='text-align:left;'>"
                + "<b>" + preferenceNames[i] + "</b>"
                + "<br><span style='font-size:10pt;color:#6B7890;'>"
                + preferenceDescriptions[i]
                + "</span></div></html>"
            );

            option.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
            );

            option.setHorizontalAlignment(
                SwingConstants.LEFT
            );

            option.setVerticalAlignment(
                SwingConstants.CENTER
            );

            option.setFocusPainted(false);
            option.setOpaque(true);
            option.setContentAreaFilled(true);
            option.setBorderPainted(true);

            option.setBackground(WHITE);
            option.setForeground(TEXT);

            option.setBorder(
                new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(12, 12, 12, 12)
                )
            );

            option.setCursor(
                Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR
                )
            );

            preferenceGroup.add(option);

            preferenceButtons[i] = option;

            preferenceCards.add(option);

            // Update selected preference
            option.addActionListener(e -> {

                preferenceCombo.setSelectedItem(
                    preferenceNames[index]
                );

                // Update card appearance
                for (int j = 0;
                     j < preferenceButtons.length;
                     j++) {

                    boolean selected =
                        preferenceButtons[j].isSelected();

                    preferenceButtons[j].setBackground(
                        selected ? LIGHT_BLUE : WHITE
                    );

                    preferenceButtons[j].setBorder(
                        new CompoundBorder(
                            new LineBorder(
                                selected ? BLUE : BORDER,
                                selected ? 2 : 1,
                                true
                            ),
                            new EmptyBorder(11, 11, 11, 11)
                        )
                    );
                }
            });
        }

        // Default selection: Fastest Journey
        preferenceButtons[0].setSelected(true);

        preferenceButtons[0].setBackground(LIGHT_BLUE);

        preferenceButtons[0].setBorder(
            new CompoundBorder(
                new LineBorder(BLUE, 2, true),
                new EmptyBorder(11, 11, 11, 11)
            )
        );

        preferenceField.add(preferenceCards);

        formCard.add(preferenceField);

        formCard.add(
            Box.createVerticalStrut(30)
        );
        // ======================================
        // SEARCH BUTTON
        // ======================================

        JButton searchButton = createButton(
            "Search Available Routes"
        );

        searchButton.addActionListener(e -> {

            Stop origin = (Stop)
                originCombo.getSelectedItem();

            Stop destination = (Stop)
                destinationCombo.getSelectedItem();

            String preference = (String)
                preferenceCombo.getSelectedItem();

            if (origin == null || destination == null) {

                showError(
                    "Please select both stations."
                );

                return;
            }

            if (origin.equals(destination)) {

                showError(
                    "Starting and destination stations must be different."
                );

                return;
            }

            listener.onSearchRequested(
                origin,
                destination,
                preference
            );
        });

        JLabel demoNote = new JLabel(
            "Demo network • Sample schedules and fares"
        );

        demoNote.setFont(
            new Font("Segoe UI", Font.PLAIN, 10)
        );

        demoNote.setForeground(MUTED);

        JPanel buttonPanel = new JPanel(
            new BorderLayout(10, 0)
        );

        buttonPanel.setBackground(WHITE);

        buttonPanel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        buttonPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 55)
        );

        buttonPanel.add(
            demoNote,
            BorderLayout.WEST
        );

        buttonPanel.add(
            searchButton,
            BorderLayout.EAST
        );

        formCard.add(buttonPanel);

        // ======================================
        // CENTER FORM ON PAGE
        // ======================================

        JPanel center = new JPanel(
            new GridBagLayout()
        );

        center.setBackground(BACKGROUND);

        GridBagConstraints gbc =
            new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);

        center.add(formCard, gbc);

        page.add(
            center,
            BorderLayout.CENTER
        );

        return page;
    }

    // ==========================================
    // SCREEN 2: JOURNEY RESULTS
    // ==========================================

    private JPanel createResultsPage() {

        JPanel page = new JPanel(new BorderLayout(0, 20));

        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(35, 35, 35, 35));

        // Back button

        JButton backButton = new JButton("← Back");

        backButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        backButton.setForeground(BLUE);
        backButton.setBackground(WHITE);
        backButton.setFocusPainted(false);

        backButton.setBorder(
                new EmptyBorder(10, 15, 10, 15)
        );

        backButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        backButton.addActionListener(
                e -> showSearchScreen()
        );

        // Results heading

        resultsRouteLabel = new JLabel("Journey Results");

        resultsRouteLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 25)
        );

        resultsRouteLabel.setForeground(TEXT);

        resultsDescriptionLabel = new JLabel(
                "Available routes for your journey."
        );

        resultsDescriptionLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        resultsDescriptionLabel.setForeground(MUTED);

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        titlePanel.setBackground(BACKGROUND);

        titlePanel.add(resultsRouteLabel);
        titlePanel.add(Box.createVerticalStrut(7));
        titlePanel.add(resultsDescriptionLabel);

        JPanel topPanel = new JPanel(
                new BorderLayout(0, 15)
        );

        topPanel.setBackground(BACKGROUND);

        topPanel.add(backButton, BorderLayout.NORTH);
        topPanel.add(titlePanel, BorderLayout.CENTER);

        page.add(topPanel, BorderLayout.NORTH);

        // Available routes heading

        resultsCountLabel = new JLabel("AVAILABLE ROUTES");

        resultsCountLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        resultsCountLabel.setForeground(MUTED);

        JPanel countPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        countPanel.setBackground(BACKGROUND);
        countPanel.add(resultsCountLabel);

        // Journey cards container

        resultCardsPanel = new JPanel();

        resultCardsPanel.setLayout(
                new BoxLayout(resultCardsPanel, BoxLayout.Y_AXIS)
        );

        resultCardsPanel.setBackground(BACKGROUND);

        resultCardsPanel.setBorder(
                new EmptyBorder(0, 0, 15, 0)
        );

        JScrollPane scrollPane = new JScrollPane(
                resultCardsPanel
        );

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(BACKGROUND);

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        JPanel centerPanel = new JPanel(
                new BorderLayout(0, 10)
        );

        centerPanel.setBackground(BACKGROUND);

        centerPanel.add(countPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        page.add(centerPanel, BorderLayout.CENTER);

        return page;
    }

    // ==========================================
    // DISPLAY JOURNEY RESULTS
    // ==========================================

    public void showResults(
            Stop origin,
            Stop destination,
            List<JourneyOption> journeys,
            String preference) {

        resultsRouteLabel.setText(
            origin.getName() + "  →  " + destination.getName()
        );

        resultsDescriptionLabel.setText(
            "Ranked according to: " + preference
        );

        resultCardsPanel.removeAll();

        if (journeys.isEmpty()) {

            resultsCountLabel.setText("0 ROUTES FOUND");

            resultCardsPanel.add(createEmptyState());

        } else {

            int displayedCount = Math.min(3, journeys.size());

            if (journeys.size() > 3) {
                resultsCountLabel.setText(
                    "SHOWING TOP " + displayedCount
                    + " OF " + journeys.size() + " ROUTES"
                );
            } else {
                resultsCountLabel.setText(
                    journeys.size() + " ROUTE(S) FOUND"
                );
            }

            for (int i = 0; i < displayedCount; i++) {

                JourneyOption journey = journeys.get(i);

                resultCardsPanel.add(
                    createJourneyCard(journey, i + 1)
                );

                resultCardsPanel.add(
                    Box.createVerticalStrut(18)
                );
            }
        }

        resultCardsPanel.revalidate();
        resultCardsPanel.repaint();

        cardLayout.show(pageContainer, RESULTS);
    }
    // ==========================================
    // NO RESULTS DISPLAY
    // ==========================================

    private JPanel createEmptyState() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(WHITE);

        panel.setBorder(
                new EmptyBorder(45, 25, 45, 25)
        );

        JLabel title = new JLabel("No Journey Available");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 20)
        );

        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "No available journey was found between these stations."
        );

        description.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        description.setForeground(MUTED);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel suggestion = new JLabel(
                "Please try different stations or another journey preference."
        );

        suggestion.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        suggestion.setForeground(MUTED);
        suggestion.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(12));
        panel.add(description);
        panel.add(Box.createVerticalStrut(8));
        panel.add(suggestion);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 200)
        );

        return panel;
    }

    // ==========================================
    // INDIVIDUAL JOURNEY CARD
    // ==========================================

    private JPanel createJourneyCard(
            JourneyOption journey,
            int number) {

        List<Trip> trips = journey.getTrips();

        Trip firstTrip = trips.get(0);
        Trip lastTrip = trips.get(trips.size() - 1);

        // ======================================
        // MAIN CARD
        // ======================================

        JPanel card = new JPanel(
            new BorderLayout(0, 20)
        );

        card.setBackground(WHITE);

        card.setBorder(
            new javax.swing.border.CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(24, 26, 24, 26)
            )
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 900)
        );

        // ======================================
        // CARD HEADER
        // ======================================

        JPanel heading = new JPanel(
            new BorderLayout(12, 0)
        );

        heading.setBackground(WHITE);

        heading.setBorder(
            new EmptyBorder(0, 0, 15, 0)
        );

        JPanel headingText = new JPanel();

        headingText.setLayout(
            new BoxLayout(headingText, BoxLayout.Y_AXIS)
        );

        headingText.setBackground(WHITE);

        JLabel optionLabel = new JLabel(
            String.format(
                Locale.US,
                "JOURNEY OPTION %02d",
                number
            )
        );

        optionLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        optionLabel.setForeground(BLUE);

        JLabel pathLabel = new JLabel(
            firstTrip.getOrigin().getName()
                + "  →  "
                + lastTrip.getDestination().getName()
        );

        pathLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 20)
        );

        pathLabel.setForeground(TEXT);

        headingText.add(optionLabel);
        headingText.add(Box.createVerticalStrut(8));
        headingText.add(pathLabel);

        JPanel badges = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 7, 0)
        );

        badges.setBackground(WHITE);

        if (number == 1) {

            badges.add(
                createPill(
                    "TOP MATCH",
                    LIGHT_BLUE,
                    BLUE
                )
            );
        }

        if (journey.isStepFreeAccessible()) {

            badges.add(
                createPill(
                    "STEP-FREE",
                    LIGHT_GREEN,
                    GREEN
                )
            );

        } else {

            badges.add(
                createPill(
                    "NOT STEP-FREE",
                    BACKGROUND,
                    MUTED
                )
            );
        }

        heading.add(headingText, BorderLayout.CENTER);
        heading.add(badges, BorderLayout.EAST);

        // ======================================
        // IMPROVED JOURNEY METRIC CARDS
        // ======================================

        JPanel metrics = new JPanel(
            new GridLayout(1, 4, 10, 0)
        );

        metrics.setBackground(WHITE);

        String[] metricTitles = {
            "TOTAL TIME",
            "RIDE TIME",
            "SAMPLE FARE",
            "TRANSFERS"
        };

        String[] metricValues = {
            journey.getTotalElapsedMinutes() + " min",
            journey.getTotalDurationMinutes() + " min",
            String.format(
                Locale.US,
                "RM %.2f",
                journey.getTotalFare()
            ),
            String.valueOf(journey.getTransferCount())
        };

        String[] metricNotes = {
            "Includes waiting and delays",
            "Time spent on services",
            "Illustrative fare only",
            "Switches to another route"
        };

        for (int i = 0; i < 4; i++) {

            JPanel tile = new JPanel();

            tile.setLayout(
                new BoxLayout(tile, BoxLayout.Y_AXIS)
            );

            tile.setBackground(
                new Color(246, 248, 252)
            );

            tile.setBorder(
                new javax.swing.border.CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(15, 16, 15, 16)
                )
            );

            JLabel metricTitle = new JLabel(
                metricTitles[i]
            );

            metricTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
            );

            metricTitle.setForeground(MUTED);

            JLabel metricValue = new JLabel(
                metricValues[i]
            );

            metricValue.setFont(
                new Font("Segoe UI", Font.BOLD, 21)
            );

            metricValue.setForeground(TEXT);

            JLabel metricNote = new JLabel(
                metricNotes[i]
            );

            metricNote.setFont(
                new Font("Segoe UI", Font.PLAIN, 10)
            );

            metricNote.setForeground(MUTED);

            tile.add(metricTitle);
            tile.add(Box.createVerticalStrut(9));
            tile.add(metricValue);
            tile.add(Box.createVerticalStrut(5));
            tile.add(metricNote);

            metrics.add(tile);
        }

        // ======================================
        // JOURNEY TIMELINE
        // ======================================

        JPanel routeDetails = new JPanel();

        routeDetails.setLayout(
            new BoxLayout(routeDetails, BoxLayout.Y_AXIS)
        );

        routeDetails.setBackground(WHITE);

        JPanel detailsHeader = new JPanel(
            new BorderLayout()
        );

        detailsHeader.setBackground(WHITE);

        JLabel detailsTitle = new JLabel(
            "JOURNEY TIMELINE"
        );

        detailsTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        detailsTitle.setForeground(MUTED);

        JLabel serviceCount = new JLabel(
            trips.size()
                + (trips.size() == 1 ? " JOURNEY LEG" : " JOURNEY LEGS")
        );

        serviceCount.setFont(
            new Font("Segoe UI", Font.BOLD, 10)
        );

        serviceCount.setForeground(MUTED);

        detailsHeader.add(
            detailsTitle,
            BorderLayout.WEST
        );

        detailsHeader.add(
            serviceCount,
            BorderLayout.EAST
        );

        detailsHeader.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        routeDetails.add(detailsHeader);

        routeDetails.add(
            Box.createVerticalStrut(15)
        );

        for (int i = 0; i < trips.size(); i++) {

            Trip trip = trips.get(i);

            // Show the connection between consecutive journey legs.
            // A connection on the same route is not counted as a transfer.

            if (i > 0) {

                Trip previousTrip = trips.get(i - 1);

                routeDetails.add(
                    createConnectionIndicator(
                        previousTrip,
                        trip
                    )
                );

                routeDetails.add(
                    Box.createVerticalStrut(8)
                );
            }

            routeDetails.add(
                createTripSegment(trip)
            );

            if (i < trips.size() - 1) {

                routeDetails.add(
                    Box.createVerticalStrut(8)
                );
            }
        }

        // ======================================
        // CARD CONTENT
        // ======================================

        JPanel content = new JPanel();

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBackground(WHITE);

        metrics.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        routeDetails.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        content.add(metrics);

        JLabel timingSummary = new JLabel(
            "Waiting time between legs: " + journey.getTotalWaitingMinutes()
                + " min  •  Recorded delays: "
                + journey.getTotalDelayMinutes() + " min"
        );
        timingSummary.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timingSummary.setForeground(MUTED);
        timingSummary.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(Box.createVerticalStrut(7));
        content.add(timingSummary);
        content.add(Box.createVerticalStrut(18));

        content.add(routeDetails);

        card.add(heading, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    // ==========================================
    // INDIVIDUAL TRIP TIMELINE
    // ==========================================

    private JPanel createTripSegment(Trip trip) {

        JPanel segment = new JPanel(
            new BorderLayout(14, 0)
        );

        segment.setBackground(WHITE);

        segment.setBorder(
            new EmptyBorder(8, 0, 8, 0)
        );

        // Timeline rail
        JPanel rail = new TimelineRail();

        segment.add(rail, BorderLayout.WEST);

        // Main trip information
        JPanel information = new JPanel(
            new BorderLayout(0, 14)
        );

        information.setBackground(WHITE);

        // Route heading
        JPanel routeHeading = new JPanel(
            new BorderLayout(10, 0)
        );

        routeHeading.setBackground(WHITE);

        JPanel routeLeft = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        routeLeft.setBackground(WHITE);

        String mode = trip.getRoute().getMode().name();

        routeLeft.add(
            createPill(
                mode,
                getModeBackground(mode),
                getModeForeground(mode)
            )
        );

        JLabel routeName = new JLabel(
            trip.getRoute().getName()
        );

        routeName.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        routeName.setForeground(TEXT);

        routeLeft.add(routeName);

        // Service status
        boolean delayed =
            trip.getDelayMinutes() > 0
                || "DELAYED".equals(trip.getStatus().name());

        String statusText;

        Color statusBackground;
        Color statusForeground;

        if (delayed) {

            statusText = "DELAYED";

            if (trip.getDelayMinutes() > 0) {
                statusText += " +" + trip.getDelayMinutes() + " MIN";
            }

            statusBackground = LIGHT_ORANGE;
            statusForeground = new Color(190, 115, 25);

        } else {

            statusText = trip.getStatus().name().replace('_', ' ');

            statusBackground = LIGHT_GREEN;
            statusForeground = GREEN;
        }

        JLabel statusLabel = createPill(
            statusText,
            statusBackground,
            statusForeground
        );

        // Individual service duration
        JLabel durationLabel = createPill(
            trip.getDurationMinutes() + " MIN RIDE",
            BACKGROUND,
            MUTED
        );

        // Group duration and status badges
        JPanel serviceBadges = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 7, 0)
        );

        serviceBadges.setBackground(WHITE);

        boolean tripStepFree =
            trip.isStepFreeAccessible()
                && trip.getOrigin().isStepFree()
                && trip.getDestination().isStepFree();

        JLabel accessibilityLabel = createPill(
            tripStepFree ? "STEP-FREE" : "NOT STEP-FREE",
            tripStepFree ? LIGHT_GREEN : BACKGROUND,
            tripStepFree ? GREEN : MUTED
        );

        serviceBadges.add(durationLabel);
        serviceBadges.add(accessibilityLabel);
        serviceBadges.add(statusLabel);

        routeHeading.add(
            routeLeft,
            BorderLayout.WEST
        );

        routeHeading.add(
            serviceBadges,
            BorderLayout.EAST
        );

        // Departure and arrival information
        JPanel stopRows = new JPanel(
            new GridLayout(2, 1, 0, 12)
        );

        stopRows.setBackground(WHITE);

        stopRows.add(
            createStopRow(
                trip.getDeparture(),
                trip.getOrigin(),
                "DEPARTURE"
            )
        );

        stopRows.add(
            createStopRow(
                trip.getEffectiveArrival(),
                trip.getDestination(),
                delayed
                    ? "ESTIMATED ARRIVAL"
                    : "ARRIVAL"
            )
        );

        information.add(
            routeHeading,
            BorderLayout.NORTH
        );

        information.add(
            stopRows,
            BorderLayout.CENTER
        );

        segment.add(
            information,
            BorderLayout.CENTER
        );

        return segment;
    }
    // ==========================================
    // TIMELINE STOP ROW
    // ==========================================

    private JPanel createStopRow(
            LocalTime time,
            Stop stop,
            String type) {

        JPanel row = new JPanel(
                new BorderLayout(15, 0)
        );

        row.setBackground(WHITE);

        // Time

        JLabel timeLabel = new JLabel(
                TIME_FORMAT.format(time)
        );

        timeLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        timeLabel.setForeground(TEXT);

        timeLabel.setPreferredSize(
                new Dimension(85, 25)
        );

        // Station information

        JPanel stationPanel = new JPanel();

        stationPanel.setLayout(
                new BoxLayout(stationPanel, BoxLayout.Y_AXIS)
        );

        stationPanel.setBackground(WHITE);

        JLabel stationLabel = new JLabel(stop.getName());

        stationLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        stationLabel.setForeground(TEXT);

        JLabel typeLabel = new JLabel(type);

        typeLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 9)
        );
        typeLabel.setForeground(MUTED);

        JLabel accessLabel = new JLabel(
            stop.isStepFree()
                ? "Step-free station access available"
                : "Step-free station access not available"
        );
        accessLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        accessLabel.setForeground(stop.isStepFree() ? GREEN : new Color(190, 115, 25));

        stationPanel.add(stationLabel);
        stationPanel.add(typeLabel);
        stationPanel.add(accessLabel);

        row.add(timeLabel, BorderLayout.WEST);
        row.add(stationPanel, BorderLayout.CENTER);

        return row;
    }

    // ==========================================
    // CONNECTION / TRANSFER INDICATOR
    // ==========================================

    private JPanel createConnectionIndicator(
            Trip previousTrip,
            Trip nextTrip) {

        JPanel connection = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        connection.setBackground(WHITE);

        connection.setBorder(
                new EmptyBorder(0, 30, 0, 0)
        );

        String previousRouteId =
            previousTrip.getRoute().getRouteId();

        String nextRouteId =
            nextTrip.getRoute().getRouteId();

        // The same route ID means the passenger stays on the same route.
        // A different route ID represents a transfer to another route.
        boolean sameRoute = Objects.equals(
            previousRouteId,
            nextRouteId
        );

        JLabel connectionTypeLabel = sameRoute
            ? createPill(
                "SAME LINE",
                LIGHT_BLUE,
                BLUE
            )
            : createPill(
                "TRANSFER",
                LIGHT_PURPLE,
                new Color(115, 85, 190)
            );

        String station = previousTrip.getDestination().getName();
        String fromMode = previousTrip.getRoute().getMode().name();
        String toMode = nextTrip.getRoute().getMode().name();

        String instruction;

        if (sameRoute) {
            instruction = "Continue on the same line at " + station;
        } else if (fromMode.equals(toMode)) {
            instruction = "Change service at " + station;
        } else {
            instruction = "Change from " + fromMode
                + " to " + toMode + " at " + station;
        }

        JLabel stationLabel = new JLabel(instruction);
        stationLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        stationLabel.setForeground(TEXT);

        long waitingMinutes = Duration.between(
                previousTrip.getEffectiveArrival(),
                nextTrip.getDeparture()
        ).toMinutes();

        String waitingText;

        if (waitingMinutes < 0) {
            waitingText = "Connection missed by "
                + Math.abs(waitingMinutes) + " min";
        } else if (waitingMinutes == 0) {
            waitingText = "No scheduled waiting time";
        } else if (sameRoute) {
            waitingText = waitingMinutes + " min waiting time";
        } else if (waitingMinutes < 5) {
            waitingText = "Short connection • "
                + waitingMinutes + " min to change";
        } else {
            waitingText = waitingMinutes + " min to change lines";
        }

        JLabel waitingLabel = new JLabel("• " + waitingText);
        waitingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        waitingLabel.setForeground(
            waitingMinutes >= 0 && waitingMinutes < 5
                ? new Color(190, 115, 25)
                : MUTED
        );

        boolean stepFreeConnection =
            previousTrip.getDestination().isStepFree()
                && nextTrip.getOrigin().isStepFree();

        String accessibilityText;

        if (sameRoute) {
            accessibilityText = stepFreeConnection
                ? "• Step-free station access"
                : "• Check station accessibility";
        } else {
            accessibilityText = stepFreeConnection
                ? "• Step-free interchange"
                : "• Check station accessibility";
        }

        JLabel accessLabel = new JLabel(accessibilityText);
        accessLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        accessLabel.setForeground(
            stepFreeConnection ? GREEN : MUTED
        );

        connection.add(connectionTypeLabel);
        connection.add(stationLabel);
        connection.add(waitingLabel);
        connection.add(accessLabel);

        return connection;
    }

    // ==========================================
    // TIMELINE RAIL GRAPHIC
    // ==========================================

    private class TimelineRail extends JPanel {

        TimelineRail() {

            setOpaque(false);

            setPreferredSize(
                    new Dimension(20, 85)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int centerX = getWidth() / 2;

            int topY = 10;

            int bottomY = getHeight() - 10;

            // Connecting line

            g2.setColor(BORDER);

            g2.setStroke(
                    new BasicStroke(2f)
            );

            g2.drawLine(
                    centerX,
                    topY,
                    centerX,
                    bottomY
            );

            // Departure point

            g2.setColor(BLUE);

            g2.fillOval(
                    centerX - 5,
                    topY - 5,
                    10,
                    10
            );

            // Arrival point

            g2.setColor(GREEN);

            g2.fillOval(
                    centerX - 5,
                    bottomY - 5,
                    10,
                    10
            );

            g2.dispose();
        }
    }

    // ==========================================
    // JOURNEY METRIC COMPONENT
    // ==========================================

    private JPanel createMetric(
            String title,
            String value,
            String description) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(
                new Color(246, 248, 252)
        );

        panel.setBorder(
                new EmptyBorder(14, 15, 14, 15)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
        );

        titleLabel.setForeground(MUTED);

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 19)
        );

        valueLabel.setForeground(TEXT);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 9)
        );

        descriptionLabel.setForeground(MUTED);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(valueLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(descriptionLabel);

        return panel;
    }

    // ==========================================
    // BADGE / PILL COMPONENT
    // ==========================================

    private JLabel createPill(
            String text,
            Color background,
            Color foreground) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Segoe UI", Font.BOLD, 9)
        );

        label.setForeground(foreground);
        label.setBackground(background);
        label.setOpaque(true);

        label.setBorder(
                new EmptyBorder(6, 9, 6, 9)
        );

        return label;
    }

    // ==========================================
    // TRANSPORT MODE COLOURS
    // ==========================================

    private Color getModeBackground(String mode) {

        return switch (mode == null ? "" : mode.toUpperCase(Locale.ROOT)) {

            case "LRT" -> new Color(252, 232, 232);

            case "MRT" -> new Color(227, 244, 233);

            case "BUS" -> new Color(229, 239, 252);

            case "KTM" -> new Color(240, 232, 250);

            case "MONORAIL" -> new Color(255, 243, 217);

            default -> BACKGROUND;
        };
    }

    private Color getModeForeground(String mode) {

        return switch (mode == null ? "" : mode.toUpperCase(Locale.ROOT)) {

            case "LRT" -> new Color(185, 55, 55);

            case "MRT" -> new Color(31, 122, 79);

            case "BUS" -> new Color(42, 101, 180);

            case "KTM" -> new Color(112, 73, 160);

            case "MONORAIL" -> new Color(153, 104, 20);

            default -> TEXT;
        };
    }
    // ==========================================
    // HEADER COMPONENT
    // ==========================================

    private JPanel createHeader(
            String title,
            String subtitle) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(BACKGROUND);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 27)
        );

        titleLabel.setForeground(TEXT);

        JLabel subtitleLabel = new JLabel(subtitle);

        subtitleLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        subtitleLabel.setForeground(MUTED);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitleLabel);

        return panel;
    }

    // ==========================================
    // FORM FIELD COMPONENT
    // ==========================================

    private JPanel createField(
            String label,
            JComponent component) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 9)
        );

        panel.setBackground(WHITE);

        JLabel title = new JLabel(label);

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );

        title.setForeground(MUTED);

        panel.add(title, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // COMBO BOX STYLING
    // ==========================================

    private void styleCombo(JComboBox<?> combo) {

        combo.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        combo.setBackground(WHITE);

        combo.setPreferredSize(
                new Dimension(280, 44)
        );

        combo.setBorder(
                new LineBorder(BORDER, 1)
        );
    }

    // ==========================================
    // BUTTON STYLING
    // ==========================================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        button.setForeground(WHITE);
        button.setBackground(BLUE);

        button.setFocusPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                new EmptyBorder(14, 25, 14, 25)
        );

        return button;
    }

    /**
     * Selects the closest sample-network station as the journey origin.
     * The distance is a straight-line estimate returned by the geocoder match.
     */
    public void setOriginStation(
            Stop stop,
            double distanceKm,
            boolean usedCachedLocation) {

        originCombo.setSelectedItem(stop);
        locationStatusLabel.setForeground(GREEN);

        String source = usedCachedLocation
            ? "previously retrieved location"
            : "OpenStreetMap";

        locationStatusLabel.setText(
            String.format(
                Locale.US,
                "Starting station set to %s (%.1f km straight-line distance) • %s",
                stop.getName(),
                distanceKm,
                source
            )
        );
    }

    public void showLocationLookupMessage(String message) {
        locationStatusLabel.setForeground(new Color(190, 115, 25));
        locationStatusLabel.setText(message);
    }

    public void setLocationLookupInProgress(boolean inProgress) {
        locationLookupButton.setEnabled(!inProgress);
        locationQueryField.setEnabled(!inProgress);
        locationLookupButton.setText(
            inProgress ? "Searching..." : "Find nearest start"
        );

        if (inProgress) {
            locationStatusLabel.setForeground(MUTED);
            locationStatusLabel.setText(
                "Searching OpenStreetMap for the address..."
            );
        }
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    public void showSearchScreen() {

        updateSidebarSelection(SEARCH);
        cardLayout.show(pageContainer, SEARCH);
    }

    public void showDisruptionsScreen() {

        updateSidebarSelection(DISRUPTIONS);
        cardLayout.show(pageContainer, DISRUPTIONS);
    }

    // ==========================================
    // ERROR MESSAGE
    // ==========================================

    public void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Journey Planner",
                JOptionPane.WARNING_MESSAGE
        );
    }
}