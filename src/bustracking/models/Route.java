package bustracking.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Route implements Serializable {
    private String id;
    private String name;
    private List<Stop> stops = new ArrayList<>();
    private double averageSpeedKmph = 30.0; 

    public Route(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public List<Stop> getStops() { return stops; }

    public double getAverageSpeedKmph() { return averageSpeedKmph; }

    public void setAverageSpeedKmph(double speed) { this.averageSpeedKmph = speed; }
    public void setName(String name) {
    this.name = name;
}


    public void addStop(Stop stop) {
        stops.add(stop);
    }

    public String displayInfo() {
        return "Route: " + name + " (" + id + "), stops=" + stops.size();
    }

    @Override
    public String toString() {
        return displayInfo();
    }
}
