package bustracking.services;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.models.Route;

import java.util.Map;

public class RouteServiceImpl implements RouteService {

    private final DataStore store;
    private final FileDataManager dataManager;

    public RouteServiceImpl(DataStore store, FileDataManager dataManager) {
        this.store = store;
        this.dataManager = dataManager;
    }

    @Override
    public void addRoute(Route route) {
        store.getRoutes().put(route.getId(), route);
        dataManager.saveData(store);
    }

    @Override
    public void updateRoute(Route route) {
        store.getRoutes().put(route.getId(), route);
        dataManager.saveData(store);
    }

    @Override
    public void deleteRoute(String routeId) {
        store.getRoutes().remove(routeId);
        dataManager.saveData(store);
    }

    @Override
    public Route getRoute(String routeId) {
        return store.getRoutes().get(routeId);
    }

    @Override
    public Map<String, Route> getAllRoutes() {
        return store.getRoutes();
    }
}
