package bustracking.services;

import bustracking.models.Bus;
import java.util.List;
import java.util.Map;

public interface BusService {
    void addBus(Bus bus);
    void updateBus(Bus bus);
    void deleteBus(String busId);
    Bus getBus(String busId);
    Map<String, Bus> getAllBuses();
    
    // needed by UI
    bustracking.data.DataStore getStore();
    bustracking.data.FileDataManager getDataManager();
}
