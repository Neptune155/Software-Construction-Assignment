
package com.transport.view;

import com.transport.disruption.Disruption;
import com.transport.disruption.DisruptionObserver;
import com.transport.disruption.DisruptionService;
import com.transport.model.Route;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DisruptionManagementPanel extends JPanel {

    // ==========================================
    // COLOUR THEME
    // ==========================================

    private static final Color BACKGROUND =
        new Color(244, 247, 252);

    private static final Color WHITE =
        Color.WHITE;

    private static final Color TEXT =
        new Color(38, 48, 68);

    private static final Color MUTED =
        new Color(125, 137, 157);

    private static final Color BLUE =
        new Color(66, 105, 225);

    private static final Color GREEN =
        new Color(34, 160, 115);

    private static final Color BORDER =
        new Color(225, 231, 240);

    private static final Color LIGHT_GREEN =
        new Color(231, 248, 240);

    private static final Color LIGHT_ORANGE =
        new Color(255, 244, 229);

    // ==========================================
    // DATA AND COMPONENTS
    // ==========================================

    private final List<Route> routes;

    private final DisruptionService disruptionService;

    private final DisruptionObserver observer;

    private JComboBox<Route> routeCombo;

    private JTextField descriptionField;

    private JSpinner delaySpinner;

    private JPanel recordsPanel;

    private JLabel summaryLabel;

    private volatile boolean disposed = false;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public DisruptionManagementPanel(
            List<Route> routes,
            DisruptionService disruptionService) {

        this.routes = List.copyOf(
            Objects.requireNonNull(routes)
        );

        this.disruptionService =
            Objects.requireNonNull(disruptionService);

        setLayout(new BorderLayout(0, 20));

        setBackground(BACKGROUND);

        setBorder(
            new EmptyBorder(35, 35, 35, 35)
        );

        // Page heading

        add(createHeader(), BorderLayout.NORTH);

        // Main content

        JPanel content = new JPanel(
            new GridLayout(1, 2, 20, 0)
        );

        content.setBackground(BACKGROUND);

        content.add(createReportCard());

        content.add(createRecordsCard());

        add(content, BorderLayout.CENTER);

        // Observer notification

        this.observer = disruption -> {

            Runnable refreshTask =
                this::refreshRecords;

            if (SwingUtilities.isEventDispatchThread()) {

                refreshTask.run();

            } else {

                SwingUtilities.invokeLater(refreshTask);
            }
        };

        disruptionService.subscribe(observer);

        refreshRecords();
    }

    // ==========================================
    // PAGE HEADER
    // ==========================================

    private JPanel createHeader() {

        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBackground(BACKGROUND);

        JLabel title = new JLabel(
            "Service Disruptions"
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 27)
        );

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Report and manage public transport service disruptions."
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        subtitle.setForeground(MUTED);

        header.add(title);

        header.add(
            Box.createVerticalStrut(8)
        );

        header.add(subtitle);

        return header;
    }

    // ==========================================
    // REPORT DISRUPTION FORM
    // ==========================================

    private JPanel createReportCard() {

        JPanel card = new JPanel();

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(WHITE);

        card.setBorder(
            new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(24, 24, 24, 24)
            )
        );

        JLabel title = new JLabel(
            "Report a Disruption"
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 19)
        );

        title.setForeground(TEXT);

        card.add(title);

        card.add(Box.createVerticalStrut(10));

        JLabel subtitle = new JLabel(
            "Provide details about the affected service."
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        subtitle.setForeground(MUTED);

        card.add(subtitle);

        card.add(Box.createVerticalStrut(30));

        // Transport route

        routeCombo = new JComboBox<>(
            routes.toArray(new Route[0])
        );

        routeCombo.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        routeCombo.setBackground(WHITE);

        routeCombo.setBorder(
            new LineBorder(BORDER, 1)
        );

        routeCombo.setPreferredSize(
            new Dimension(280, 45)
        );

        addField(
            card,
            "AFFECTED TRANSPORT ROUTE",
            routeCombo
        );

        card.add(Box.createVerticalStrut(20));

        // Description

        descriptionField = new JTextField();

        descriptionField.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        descriptionField.setBorder(
            new LineBorder(BORDER, 1)
        );

        descriptionField.setPreferredSize(
            new Dimension(280, 45)
        );

        descriptionField.setToolTipText(
            "Maximum 100 characters"
        );

        addField(
            card,
            "DISRUPTION DESCRIPTION",
            descriptionField
        );

        card.add(Box.createVerticalStrut(20));

        // Estimated delay

        delaySpinner = new JSpinner(
            new SpinnerNumberModel(0, 0, 240, 5)
        );

        delaySpinner.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        delaySpinner.setPreferredSize(
            new Dimension(280, 45)
        );

        addField(
            card,
            "ESTIMATED DELAY (MINUTES)",
            delaySpinner
        );

        card.add(Box.createVerticalStrut(30));

        // Submit button

        JButton reportButton = createButton(
            "Report Disruption"
        );

        reportButton.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        reportButton.setEnabled(!routes.isEmpty());

        reportButton.addActionListener(
            e -> submitReport()
        );

        card.add(reportButton);

        card.add(Box.createVerticalStrut(20));

        JLabel note = new JLabel(
            "<html>Disruption records are saved locally in data/disruptions.csv. "
            + "They do not change journey calculations or sample transport schedules.</html>"
        );

        note.setFont(
            new Font("Segoe UI", Font.PLAIN, 11)
        );

        note.setForeground(MUTED);

        note.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(note);

        return card;
    }

    // ==========================================
    // DISRUPTION RECORDS
    // ==========================================

    private JPanel createRecordsCard() {

        JPanel card = new JPanel(
            new BorderLayout(0, 15)
        );

        card.setBackground(WHITE);

        card.setBorder(
            new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(22, 22, 22, 22)
            )
        );

        JPanel heading = new JPanel(
            new BorderLayout(0, 8)
        );

        heading.setBackground(WHITE);

        JLabel title = new JLabel(
            "Disruption Records"
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 19)
        );

        title.setForeground(TEXT);

        summaryLabel = new JLabel(
            "0 ACTIVE | 0 RESOLVED"
        );

        summaryLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 10)
        );

        summaryLabel.setForeground(MUTED);

        heading.add(title, BorderLayout.NORTH);

        heading.add(summaryLabel, BorderLayout.SOUTH);

        card.add(heading, BorderLayout.NORTH);

        // Records container

        recordsPanel = new JPanel();

        recordsPanel.setLayout(
            new BoxLayout(recordsPanel, BoxLayout.Y_AXIS)
        );

        recordsPanel.setBackground(WHITE);

        JScrollPane scrollPane = new JScrollPane(
            recordsPanel
        );

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(WHITE);

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    // ==========================================
    // SUBMIT DISRUPTION
    // ==========================================

    private void submitReport() {

        Route selectedRoute =
            (Route) routeCombo.getSelectedItem();

        if (selectedRoute == null) {

            showError("Please select a transport route.");

            return;
        }

        String description =
            descriptionField.getText();

        int delay =
            ((Number) delaySpinner.getValue()).intValue();

        try {

            Disruption disruption =
                disruptionService.reportDisruption(
                    selectedRoute,
                    description,
                    delay
                );

            descriptionField.setText("");

            delaySpinner.setValue(0);

            refreshRecords();

            JOptionPane.showMessageDialog(
                this,
                "Disruption " + disruption.id()
                    + " reported successfully.",
                "Disruption Reported",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException exception) {

            showError(exception.getMessage());
        }
    }

    // ==========================================
    // REFRESH RECORDS
    // ==========================================

    private void refreshRecords() {

        if (disposed) {
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {

            SwingUtilities.invokeLater(
                this::refreshRecords
            );

            return;
        }

        List<Disruption> records =
            new ArrayList<>(
                disruptionService.getDisruptions()
            );

        records.sort(
            Comparator.comparing(
                Disruption::active
            ).reversed()
        );

        long activeCount = records.stream()
            .filter(Disruption::active)
            .count();

        long resolvedCount =
            records.size() - activeCount;

        summaryLabel.setText(
            activeCount + " ACTIVE | "
                + resolvedCount + " RESOLVED"
        );

        recordsPanel.removeAll();

        if (records.isEmpty()) {

            JLabel emptyLabel = new JLabel(
                "No disruptions reported yet."
            );

            emptyLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
            );

            emptyLabel.setForeground(MUTED);

            emptyLabel.setBorder(
                new EmptyBorder(30, 10, 30, 10)
            );

            emptyLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
            );

            recordsPanel.add(emptyLabel);

        } else {

            for (Disruption disruption : records) {

                recordsPanel.add(
                    createDisruptionCard(disruption)
                );

                recordsPanel.add(
                    Box.createVerticalStrut(12)
                );
            }
        }

        recordsPanel.revalidate();

        recordsPanel.repaint();
    }

    // ==========================================
    // INDIVIDUAL DISRUPTION CARD
    // ==========================================

    private JPanel createDisruptionCard(
            Disruption disruption) {

        JPanel card = new JPanel(
            new BorderLayout(0, 10)
        );

        card.setBackground(
            new Color(248, 250, 253)
        );

        card.setBorder(
            new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(14, 15, 14, 15)
            )
        );

        card.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 190)
        );

        // Route and status

        JPanel heading = new JPanel(
            new BorderLayout(8, 0)
        );

        heading.setBackground(
            new Color(248, 250, 253)
        );

        JLabel routeLabel = new JLabel(
            disruption.routeName()
        );

        routeLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        routeLabel.setForeground(TEXT);

        JLabel statusLabel = createPill(
            disruption.active() ? "ACTIVE" : "RESOLVED",
            disruption.active() ? LIGHT_ORANGE : LIGHT_GREEN,
            disruption.active() ? new Color(190, 115, 25) : GREEN
        );

        heading.add(routeLabel, BorderLayout.CENTER);

        heading.add(statusLabel, BorderLayout.EAST);

        card.add(heading, BorderLayout.NORTH);

        // Description

        JTextArea description = new JTextArea(
            disruption.description()
        );

        description.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        description.setForeground(TEXT);

        description.setLineWrap(true);

        description.setWrapStyleWord(true);

        description.setEditable(false);

        description.setFocusable(false);

        description.setOpaque(false);

        card.add(description, BorderLayout.CENTER);

        // Record details

        JPanel footer = new JPanel(
            new BorderLayout(8, 0)
        );

        footer.setBackground(
            new Color(248, 250, 253)
        );

        JLabel details = new JLabel(
            disruption.id()
                + " | " + disruption.routeId()
                + " | " + disruption.delayMinutes()
                + " min delay"
        );

        details.setFont(
            new Font("Segoe UI", Font.PLAIN, 10)
        );

        details.setForeground(MUTED);

        footer.add(details, BorderLayout.CENTER);

        if (disruption.active()) {

            JButton resolveButton = new JButton("Resolve");

            resolveButton.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
            );

            resolveButton.setForeground(BLUE);

            resolveButton.setBackground(WHITE);

            resolveButton.setFocusPainted(false);

            resolveButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );

            resolveButton.setBorder(
                new EmptyBorder(7, 12, 7, 12)
            );

            resolveButton.addActionListener(
                e -> resolveDisruption(disruption)
            );

            footer.add(
                resolveButton,
                BorderLayout.EAST
            );
        }

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    // ==========================================
    // RESOLVE DISRUPTION
    // ==========================================

    private void resolveDisruption(
            Disruption disruption) {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Resolve disruption " + disruption.id() + "?",
            "Confirm Resolution",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean resolved =
            disruptionService.resolveDisruption(
                disruption.id()
            );

        if (!resolved) {

            showError(
                "Unable to resolve this disruption."
            );

            return;
        }

        refreshRecords();
    }

    // ==========================================
    // FORM FIELD HELPER
    // ==========================================

    private void addField(
            JPanel parent,
            String label,
            JComponent component) {

        JPanel field = new JPanel(
            new BorderLayout(0, 8)
        );

        field.setBackground(WHITE);

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 10)
        );

        fieldLabel.setForeground(MUTED);

        field.add(fieldLabel, BorderLayout.NORTH);

        field.add(component, BorderLayout.CENTER);

        field.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        field.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 75)
        );

        parent.add(field);
    }

    // ==========================================
    // PILL COMPONENT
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
    // BUTTON COMPONENT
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
            new EmptyBorder(13, 20, 13, 20)
        );

        return button;
    }

    // ==========================================
    // ERROR MESSAGE
    // ==========================================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Service Disruptions",
            JOptionPane.WARNING_MESSAGE
        );
    }

    // ==========================================
    // CLEAN UP OBSERVER
    // ==========================================

    public void dispose() {

        disposed = true;

        disruptionService.unsubscribe(observer);
    }
}
