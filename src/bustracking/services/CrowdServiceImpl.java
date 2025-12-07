package bustracking.services;

import bustracking.data.DataStore;
import bustracking.models.*;

public class CrowdServiceImpl implements CrowdService {

    private final DataStore store;

    public CrowdServiceImpl(DataStore store) {
        this.store = store;
    }

    @Override
    public int getPassengerCount(String busId) {
        int count = 0;

        for (User u : store.getUsers().values()) {
            if (u.getCurrentBusId() != null &&
                u.getCurrentBusId().equals(busId)) {
                count++;
            }
        }

        return count;
    }

    @Override
    public CrowdLevel getCrowdLevel(Bus bus) {
        int passengers = getPassengerCount(bus.getId());
        int capacity = bus.getCapacity();

        if (capacity == 0) return CrowdLevel.LOW;

        double ratio = (double) passengers / capacity;

        if (ratio < 0.4) return CrowdLevel.LOW;
        if (ratio < 0.8) return CrowdLevel.MEDIUM;

        return CrowdLevel.HIGH;
    }
}
