package bustracking.services;

import bustracking.models.Bus;

public interface TrackingService {
    void startSimulation(Bus bus);
    void stopSimulation(Bus bus);
}
