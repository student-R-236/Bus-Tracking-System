package bustracking.data;

import bustracking.models.*;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

// Serializable container for ALL system data.
public class DataStore implements Serializable {

    private Map<String, User> users = new HashMap<>();
    private Map<String, Bus> buses = new HashMap<>();
    private Map<String, Route> routes = new HashMap<>();

    public Map<String, User> getUsers() {
        return users;
    }

    public Map<String, Bus> getBuses() {
        return buses;
    }

    public Map<String, Route> getRoutes() {
        return routes;
    }
}
