package bustracking.services;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.models.Bus;

import java.util.Map;

public class BusServiceImpl implements BusService {

    private final DataStore store;
    private final FileDataManager dataManager;

    public BusServiceImpl(DataStore store, FileDataManager dataManager) {
        this.store = store;
        this.dataManager = dataManager;
    }

    @Override
    public void addBus(Bus bus) {
        store.getBuses().put(bus.getId(), bus);
        dataManager.saveData(store);
    }

    @Override
    public void updateBus(Bus bus) {
        store.getBuses().put(bus.getId(), bus);
        dataManager.saveData(store);
    }

    @Override
    public void deleteBus(String busId) {
        store.getBuses().remove(busId);
        dataManager.saveData(store);
    }

    @Override
    public Bus getBus(String busId) {
        return store.getBuses().get(busId);
    }

    @Override
    public Map<String, Bus> getAllBuses() {
        return store.getBuses();
    }

    @Override
    public DataStore getStore() {
        return store;
    }

    @Override
    public FileDataManager getDataManager() {
        return dataManager;
    }
}
