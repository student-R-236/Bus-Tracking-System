package bustracking.data;

import bustracking.models.*;
import bustracking.data.DataManager;

import java.io.*;

public class FileDataManager implements DataManager {

    private final String filePath;

    public FileDataManager(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public DataStore loadData() {
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("[DataManager] No data file found. Creating default database…");

            DataStore store = new DataStore();

            // Default Admin
            Admin admin = new Admin(
                    "admin1",
                    "Default Admin",
                    "admin@example.com",    
                    "9999999999",
                    "admin123"
            );
            store.getUsers().put(admin.getEmail(), admin);

            // Default User
            User user = new User(
                    "user1",
                    "Sample User",
                    "user@example.com",
                    "8888888888",
                    "user123",
                    UserRole.USER
            );
            store.getUsers().put(user.getEmail(), user);

            // Default Route
            Route route = new Route("R1", "City Center Loop");
            route.addStop(new Stop("S1", "Station", 0));
            route.addStop(new Stop("S2", "Mall", 5));
            route.addStop(new Stop("S3", "University", 10));
            route.addStop(new Stop("S4", "Airport", 18));
            store.getRoutes().put(route.getId(), route);

            // Default Bus
            Bus bus = new Bus("B1", "City Bus 1", route.getId(), 50);
            store.getBuses().put(bus.getId(), bus);

            saveData(store);
            return store;
        }

        // Load serialized data file
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            System.out.println("[DataManager] Loaded existing data.");
            return (DataStore) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("[DataManager] Error loading data. Using empty database.");
            return new DataStore();
        }
    }

    @Override
    public void saveData(DataStore store) {
        try {
            File file = new File(filePath);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(store);
            }

            System.out.println("[DataManager] Data saved successfully.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
