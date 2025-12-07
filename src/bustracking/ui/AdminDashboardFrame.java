package bustracking.ui;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.models.Admin;
import bustracking.models.Bus;
import bustracking.models.Route;
import bustracking.services.BusService;
import bustracking.services.RouteService;

import javax.swing.*;
import java.awt.*;
import java.util.Collection;

public class AdminDashboardFrame extends JFrame {

    private final Admin admin;
    private final BusService busService;
    private final RouteService routeService;
    private final DataStore store;
    private final FileDataManager dataManager;

    private DefaultListModel<Bus> busListModel;
    private DefaultListModel<Route> routeListModel;

    private JList<Bus> busList;
    private JList<Route> routeList;

    public AdminDashboardFrame(Admin admin,BusService busService,RouteService routeService) {

        super("Admin Dashboard - " + admin.getName());

        this.admin = admin;
        this.busService = busService;
        this.routeService = routeService;
        this.store = busService.getStore();
        this.dataManager = busService.getDataManager();

        initUI();
    }

    private void initUI() {

        setSize(750, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Buses", createBusPanel());
        tabs.add("Routes", createRoutePanel());

        add(tabs);
    }

    private JPanel createBusPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        busListModel = new DefaultListModel<>();
        busList = new JList<>(busListModel);

        refreshBusList();

        JPanel btnPanel = new JPanel();

        JButton addBtn = new JButton("Add Bus");
        JButton editBtn = new JButton("Edit Bus");
        JButton deleteBtn = new JButton("Delete Bus");

        addBtn.addActionListener(e -> addBus());
        editBtn.addActionListener(e -> editBus());
        deleteBtn.addActionListener(e -> deleteBus());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);

        panel.add(new JScrollPane(busList), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshBusList() {
        busListModel.clear();
        Collection<Bus> buses = store.getBuses().values();
        for (Bus b : buses) {
            busListModel.addElement(b);
        }
    }

    private void addBus() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField routeField = new JTextField();
        JTextField capacityField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2));
        panel.add(new JLabel("Bus ID:"));
        panel.add(idField);
        panel.add(new JLabel("Bus Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Route ID:"));
        panel.add(routeField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capacityField);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Add Bus", JOptionPane.OK_CANCEL_OPTION);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String routeId = routeField.getText().trim();
                int capacity = Integer.parseInt(capacityField.getText().trim());

                Bus bus = new Bus(id, name, routeId, capacity);
                busService.addBus(bus);

                dataManager.saveData(store);
                refreshBusList();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
            }
        }
    }

    private void editBus() {
        Bus selected = busList.getSelectedValue();
        if (selected == null) return;

        JTextField nameField = new JTextField(selected.getName());
        JTextField routeField = new JTextField(selected.getRouteId());
        JTextField capacityField = new JTextField(String.valueOf(selected.getCapacity()));

        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Bus Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Route ID:"));
        panel.add(routeField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capacityField);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Edit Bus", JOptionPane.OK_CANCEL_OPTION);

        if (res == JOptionPane.OK_OPTION) {
            try {
                selected.setRouteId(routeField.getText().trim());
                selected.setCapacity(Integer.parseInt(capacityField.getText().trim()));

                dataManager.saveData(store);
                refreshBusList();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
            }
        }
    }

    private void deleteBus() {
        Bus selected = busList.getSelectedValue();
        if (selected == null) return;

        int res = JOptionPane.showConfirmDialog(this,
                "Delete bus " + selected.getName() + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (res == JOptionPane.YES_OPTION) {
            store.getBuses().remove(selected.getId());
            dataManager.saveData(store);
            refreshBusList();
        }
    }

    // -------------------------------------------------------------
    // ROUTE MANAGEMENT PANEL
    // -------------------------------------------------------------
    private JPanel createRoutePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        routeListModel = new DefaultListModel<>();
        routeList = new JList<>(routeListModel);

        refreshRouteList();

        JPanel btnPanel = new JPanel();

        JButton addBtn = new JButton("Add Route");
        JButton editBtn = new JButton("Edit Route");
        JButton deleteBtn = new JButton("Delete Route");

        // NEW MANAGE STOPS BUTTON
        JButton manageStopsBtn = new JButton("Manage Stops");

        addBtn.addActionListener(e -> addRoute());
        editBtn.addActionListener(e -> editRoute());
        deleteBtn.addActionListener(e -> deleteRoute());

        manageStopsBtn.addActionListener(e -> manageStops());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(manageStopsBtn);

        panel.add(new JScrollPane(routeList), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshRouteList() {
        routeListModel.clear();
        Collection<Route> routes = store.getRoutes().values();
        for (Route r : routes) {
            routeListModel.addElement(r);
        }
    }

    private void addRoute() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(new JLabel("Route ID:"));
        panel.add(idField);
        panel.add(new JLabel("Route Name:"));
        panel.add(nameField);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Add Route", JOptionPane.OK_CANCEL_OPTION);

        if (res == JOptionPane.OK_OPTION) {
            try {
                Route route = new Route(idField.getText().trim(), nameField.getText().trim());
                routeService.addRoute(route);

                dataManager.saveData(store);
                refreshRouteList();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
            }
        }
    }

    private void editRoute() {
        Route selected = routeList.getSelectedValue();
        if (selected == null) return;

        JTextField nameField = new JTextField(selected.getName());

        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.add(new JLabel("Route Name:"));
        panel.add(nameField);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Edit Route", JOptionPane.OK_CANCEL_OPTION);

        if (res == JOptionPane.OK_OPTION) {
            selected.setName(nameField.getText().trim());
            dataManager.saveData(store);
            refreshRouteList();
        }
    }

    private void deleteRoute() {
        Route selected = routeList.getSelectedValue();
        if (selected == null) return;

        int res = JOptionPane.showConfirmDialog(this,
                "Delete route " + selected.getName() + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (res == JOptionPane.YES_OPTION) {
            store.getRoutes().remove(selected.getId());
            dataManager.saveData(store);
            refreshRouteList();
        }
    }

    // -------------------------------------------------------------
    // STOP MANAGEMENT
    // -------------------------------------------------------------
    private void manageStops() {
        Route selected = routeList.getSelectedValue();

        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a route first!");
            return;
        }

        ManageStopsFrame stopsFrame =
        new ManageStopsFrame(selected, store, dataManager);

        stopsFrame.addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
    public void windowClosed(java.awt.event.WindowEvent e) {
        refreshRouteList();   // refresh list after closing the window
    }
    });

    stopsFrame.setVisible(true);

    }
}
