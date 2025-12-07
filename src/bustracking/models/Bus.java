package bustracking.models;

import java.io.Serializable;

public class Bus implements Serializable {
    private String id;
    private String name;
    private String routeId;
    private int capacity;
    private int currentStopIndex; // index in route's stops list
    private boolean active;

    public Bus(String id, String name, String routeId, int capacity) {
        this.id = id;
        this.name = name;
        this.routeId = routeId;
        this.capacity = capacity;
        this.currentStopIndex = 0;
        this.active = true;
    }

    public String getId() { 
        return id; 
    }

    public String getName() { 
        return name; 
    }

    public String getRouteId() { 
        return routeId; 
    }
    public void setRouteId(String routeId) { 
        this.routeId = routeId; 
    }

    public int getCapacity() { 
        return capacity; 
    }
    public void setCapacity(int capacity) { 
        this.capacity = capacity; 
    }

    public int getCurrentStopIndex() { 
        return currentStopIndex; 
    }
    public void setCurrentStopIndex(int currentStopIndex) { 
        this.currentStopIndex = currentStopIndex; 
    }

    public boolean isActive() { 
        return active; 
    }
    public void setActive(boolean active) { 
        this.active = active; 
    }

    public String displayInfo() {
        return "Bus: " + name + " [id=" + id + ", route=" + routeId + "]";
    }

    @Override
    public String toString() {
        return displayInfo();
    }
}
