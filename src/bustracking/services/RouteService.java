package bustracking.services;

import bustracking.models.Route;
import java.util.Map;

public interface RouteService {
    void addRoute(Route route);
    void updateRoute(Route route);
    void deleteRoute(String routeId);
    Route getRoute(String routeId);
    Map<String, Route> getAllRoutes();
}
