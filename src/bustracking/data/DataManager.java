package bustracking.data;

import bustracking.data.DataStore;

// Abstraction for persistence operations
public interface DataManager {
    DataStore loadData();
    void saveData(DataStore store);
}
