package bustracking;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.services.*;
import bustracking.ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        String dataFilePath = "data/bus-tracking.ser";

        FileDataManager dataManager = new FileDataManager(dataFilePath);

        
        DataStore store = dataManager.loadData();

        // ----------------------
        // 3. CREATE SERVICES
        // ----------------------
        AuthService authService = new AuthServiceImpl(store);
        BusService busService = new BusServiceImpl(store, dataManager);
        RouteService routeService = new RouteServiceImpl(store, dataManager);
        CrowdService crowdService = new CrowdServiceImpl(store);
        TrackingService trackingService = new TrackingServiceImpl(store, dataManager);

        // ----------------------
        // 4. START BUS SIMULATIONS
        // ----------------------
        store.getBuses().values().forEach(trackingService::startSimulation);

        // ----------------------
        // 5. SHOW LOGIN SCREEN
        // ----------------------
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame(
                    authService,
                    busService,
                    routeService,
                    trackingService,
                    crowdService,
                    store,
                    dataManager
            );
            login.setVisible(true);
        });
    }
}
