package bustracking.ui;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.models.Route;
import bustracking.models.Stop;

import javax.swing.*;
import java.awt.*;

public class ManageStopsFrame extends JFrame {

    private final Route route;
    private final DataStore store;
    private final FileDataManager dataManager;

    private DefaultListModel<Stop> stopListModel;
    private JList<Stop> stopList;

    public ManageStopsFrame(Route route, DataStore store, FileDataManager dataManager) {
        super("Manage Stops - " + route.getName());
        this.route = route;
        this.store = store;
        this.dataManager = dataManager;

        initUI();
    }

    private void initUI() {
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        stopListModel = new DefaultListModel<>();
        stopList = new JList<>(stopListModel);

        refreshList();

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Add Stop");
        JButton editBtn = new JButton("Edit Stop");
        JButton deleteBtn = new JButton("Delete Stop");

        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteStop());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);

        add(new JScrollPane(stopList), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void refreshList() {
        stopListModel.clear();
        for (Stop s : route.getStops()) {
            stopListModel.addElement(s);
        }
    }

    private void showAddDialog() {
        JTextField nameField = new JTextField();
        JTextField distanceField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(new JLabel("Stop Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Distance (km):"));
        panel.add(distanceField);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Add Stop", JOptionPane.OK_CANCEL_OPTION);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                double dist = Double.parseDouble(distanceField.getText().trim());

                String id = "S" + (route.getStops().size() + 1);

                Stop stop = new Stop(id, name, dist);
                route.getStops().add(stop);

                dataManager.saveData(store);
                refreshList();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid input!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditDialog() {
        Stop selected = stopList.getSelectedValue();
        if (selected == null) return;

        JTextField nameField = new JTextField(selected.getName());
        JTextField distanceField = new JTextField(String.valueOf(selected.getDistanceFromStartKm()));

        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(new JLabel("Stop Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Distance (km):"));
        panel.add(distanceField);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Edit Stop", JOptionPane.OK_CANCEL_OPTION);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String newName = nameField.getText().trim();
                double newDist = Double.parseDouble(distanceField.getText().trim());

                Stop updated = new Stop(selected.getId(), newName, newDist);

                int idx = route.getStops().indexOf(selected);
                route.getStops().set(idx, updated);

                dataManager.saveData(store);
                refreshList();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid input!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteStop() {
        Stop selected = stopList.getSelectedValue();
        if (selected == null) return;

        int res = JOptionPane.showConfirmDialog(this,
                "Delete stop: " + selected.getName() + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (res == JOptionPane.YES_OPTION) {
            route.getStops().remove(selected);
            dataManager.saveData(store);
            refreshList();
        }
    }
}
