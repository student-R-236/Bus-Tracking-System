package bustracking.services;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.models.Bus;
import bustracking.models.Route;

public class TrackingServiceImpl implements TrackingService {

    private final DataStore store;
    private final FileDataManager dataManager;

    public TrackingServiceImpl(DataStore store, FileDataManager dataManager) {
        this.store = store;
        this.dataManager = dataManager;
    }

    @Override
    public void startSimulation(Bus bus) {
        new Thread(() -> simulateMovement(bus)).start();
    }

    @Override
    public void stopSimulation(Bus bus) {
        bus.setActive(false);
    }

    private void simulateMovement(Bus bus) {
        try {
            while (bus.isActive()) {

                Route route = store.getRoutes().get(bus.getRouteId());
                if (route == null || route.getStops().isEmpty()) return;

                int idx = bus.getCurrentStopIndex();
                idx = (idx + 1) % route.getStops().size();

                bus.setCurrentStopIndex(idx);

                dataManager.saveData(store);

                Thread.sleep(5000);

            }
        } catch (Exception ignored) {}
    }
}
