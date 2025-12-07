package bustracking.ui;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.models.*;
import bustracking.services.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.*;
import javax.swing.Timer;


public class UserDashboardFrame extends JFrame {

    private final User user;
    private final BusService busService;
    private final RouteService routeService;
    private final TrackingService trackingService;
    private final CrowdService crowdService;
    private final DataStore store;
    private final FileDataManager dataManager;

    // UI components
    private DefaultListModel<Bus> busListModel;
    private JList<Bus> busList;

    private JTextArea routeInfoArea;
    private JLabel currentStopLabel;
    private JLabel etaLabel;
    private JLabel crowdLabel;

    private JButton boardBtn;
    private JButton leaveBtn;

    private Timer refreshTimer;

    public UserDashboardFrame(User user,
                              BusService busService,
                              RouteService routeService,
                              TrackingService trackingService,
                              CrowdService crowdService,
                              DataStore store,
                              FileDataManager dataManager) {

        super("User Dashboard - " + user.getName());

        this.user = user;
        this.busService = busService;
        this.routeService = routeService;
        this.trackingService = trackingService;
        this.crowdService = crowdService;
        this.store = store;
        this.dataManager = dataManager;

        initUI();
        startAutoRefresh();
    }

    private void initUI() {
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // -----------------------------
        // LEFT SIDE — BUS LIST (JList)
        // -----------------------------
        busListModel = new DefaultListModel<>();
        busList = new JList<>(busListModel);

        busList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        busList.addListSelectionListener(e -> updateSelectedBusDetails());

        refreshBusList();

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("Available Buses"), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(busList), BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);

        // -----------------------------
        // RIGHT SIDE — BUS DETAILS
        // -----------------------------
        JPanel rightPanel = new JPanel(new BorderLayout());

        // Bus info text area
        routeInfoArea = new JTextArea();
        routeInfoArea.setEditable(false);

        // Labels
        currentStopLabel = new JLabel("Current Stop: -");
        etaLabel = new JLabel("ETA: -");
        crowdLabel = new JLabel("Crowd Level: -");

        // Buttons
        boardBtn = new JButton("Board Bus");
        leaveBtn = new JButton("Leave Bus");

        boardBtn.addActionListener(e -> boardSelectedBus());
        leaveBtn.addActionListener(e -> leaveSelectedBus());

        JPanel infoPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        infoPanel.add(currentStopLabel);
        infoPanel.add(etaLabel);
        infoPanel.add(crowdLabel);
        infoPanel.add(boardBtn);
        infoPanel.add(leaveBtn);

        rightPanel.add(new JScrollPane(routeInfoArea), BorderLayout.CENTER);
        rightPanel.add(infoPanel, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);

        updateBoardLeaveButtons(null); // Start disabled
    }

    // ==============================================
    // REFRESH BUS LIST
    // ==============================================
    private void refreshBusList() {
        busListModel.clear();

        for (Bus bus : store.getBuses().values()) {
            busListModel.addElement(bus);
        }
    }
    private void softRefreshBusList() {
        for (int i = 0; i < busListModel.size(); i++) {
            Bus bus = busListModel.getElementAt(i);
            // Trigger UI update by resetting the same object
            busListModel.set(i, bus);
        }
    }

    // ==============================================
    // AUTO REFRESH (Crowd + Movement)
    // ==============================================
    private void startAutoRefresh() {
        refreshTimer = new Timer(2000, e -> {
            softRefreshBusList();
            updateSelectedBusDetails();
        });
        refreshTimer.start();
    }

    // ==============================================
    // WHEN USER SELECTS A BUS
    // ==============================================
    private void updateSelectedBusDetails() {
        Bus selected = busList.getSelectedValue();
        if (selected == null) {
            routeInfoArea.setText("");
            updateBoardLeaveButtons(null);
            return;
        }

        Route route = store.getRoutes().get(selected.getRouteId());
        if (route == null) {
            routeInfoArea.setText("No route found.");
            return;
        }

        // Display route stops
        StringBuilder sb = new StringBuilder();
        sb.append("Route: ").append(route.getName()).append("\n\n");

        List<Stop> stops = route.getStops();
        for (int i = 0; i < stops.size(); i++) {
            sb.append((i + 1)).append(". ").append(stops.get(i).getName())
              .append(" (").append(stops.get(i).getDistanceFromStartKm())
              .append(" km)\n");
        }

        routeInfoArea.setText(sb.toString());

        // Show current stop
        int idx = selected.getCurrentStopIndex();
        if (idx < stops.size()) {
            currentStopLabel.setText("Current Stop: " + stops.get(idx).getName());
        }

        // ETA: time to next stop
        etaLabel.setText("ETA: " + calculateETA(selected) + " mins");

        // Crowd level (REAL USERS)
        CrowdLevel level = crowdService.getCrowdLevel(selected);
        crowdLabel.setText("Crowd Level: " + level);

        updateBoardLeaveButtons(selected);
    }

    // ==============================================
    // ETA CALCULATION
    // ==============================================
    private int calculateETA(Bus bus) {
        Route route = store.getRoutes().get(bus.getRouteId());
        if (route == null) return -1;

        List<Stop> stops = route.getStops();
        int idx = bus.getCurrentStopIndex();

        if (idx >= stops.size() - 1) return 0; 

        double dist1 = stops.get(idx).getDistanceFromStartKm();
        double dist2 = stops.get(idx + 1).getDistanceFromStartKm();
        double distance = dist2 - dist1;

        double time = distance / route.getAverageSpeedKmph() * 60;
        return (int) Math.round(time);
    }

    // ==============================================
    // BOARD BUS
    // ==============================================
    private void boardSelectedBus() {
        Bus selected = busList.getSelectedValue();
        if (selected == null) return;

        user.setCurrentBusId(selected.getId());
        dataManager.saveData(store); // save to file

        updateSelectedBusDetails();
    }

    // ==============================================
    // LEAVE BUS
    // ==============================================
    private void leaveSelectedBus() {
        user.setCurrentBusId(null);
        dataManager.saveData(store);

        updateSelectedBusDetails();
    }
    

    // ==============================================
    // ENABLE / DISABLE BUTTONS
    // ==============================================
    private void updateBoardLeaveButtons(Bus selected) {
        if (selected == null) {
            boardBtn.setEnabled(false);
            leaveBtn.setEnabled(false);
            return;
        }

        boolean alreadyOnThisBus = selected.getId().equals(user.getCurrentBusId());

        boardBtn.setEnabled(!alreadyOnThisBus);
        leaveBtn.setEnabled(alreadyOnThisBus);
    }
}
