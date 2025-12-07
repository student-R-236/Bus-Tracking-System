package bustracking.models;

import java.io.Serializable;

public class Stop implements Serializable {
    private String id;
    private String name;
    private double distanceFromStartKm; // cumulative distance

    public Stop(String id, String name, double distanceFromStartKm) {
        this.id = id;
        this.name = name;
        this.distanceFromStartKm = distanceFromStartKm;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public double getDistanceFromStartKm() { return distanceFromStartKm; }

    @Override
    public String toString() {
        return name + " (" + distanceFromStartKm + " km)";
    }
}
