package bustracking.services;

import bustracking.models.Bus;
import bustracking.models.CrowdLevel;

public interface CrowdService {
    int getPassengerCount(String busId);
    CrowdLevel getCrowdLevel(Bus bus);
}
