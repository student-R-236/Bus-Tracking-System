package bustracking.ui;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.exceptions.InvalidCredentialsException;
import bustracking.models.Admin;
import bustracking.models.User;
import bustracking.models.UserRole;
import bustracking.services.*;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final BusService busService;
    private final RouteService routeService;
    private final TrackingService trackingService;
    private final CrowdService crowdService;
    private final DataStore store;
    private final FileDataManager dataManager;

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginFrame(AuthService authService,
                      BusService busService,
                      RouteService routeService,
                      TrackingService trackingService,
                      CrowdService crowdService,
                      DataStore store,
                      FileDataManager dataManager) {

        super("Bus Tracking System - Login");

        this.authService = authService;
        this.busService = busService;
        this.routeService = routeService;
        this.trackingService = trackingService;
        this.crowdService = crowdService;
        this.store = store;
        this.dataManager = dataManager;

        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 260);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        panel.add(new JLabel("Email:"));
        emailField = new JTextField("admin@example.com");
        panel.add(emailField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField("admin123");
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> doLogin());
        panel.add(loginButton);

        // NEW: Register button
        JButton registerButton = new JButton("Register");
        registerButton.addActionListener(e -> {
            RegistrationFrame reg = new RegistrationFrame(store, dataManager);
            reg.setVisible(true);
        });
        panel.add(registerButton);

        add(panel);
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(email, password);

            if (user.getRole() == UserRole.ADMIN) {
                AdminDashboardFrame adminFrame =
                    new AdminDashboardFrame((Admin) user, busService, routeService);
                adminFrame.setVisible(true);

            } else {
                UserDashboardFrame userFrame =
                    new UserDashboardFrame(user, busService, routeService, trackingService, crowdService, store, dataManager);
                userFrame.setVisible(true);
            }

            dispose();

        } catch (InvalidCredentialsException ex) {
            JOptionPane.showMessageDialog(this, 
                ex.getMessage(), 
                "Login Failed", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
