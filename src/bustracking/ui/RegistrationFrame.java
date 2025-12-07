package bustracking.ui;

import bustracking.data.DataStore;
import bustracking.data.FileDataManager;
import bustracking.models.Admin;
import bustracking.models.User;
import bustracking.models.UserRole;
import bustracking.util.ValidationUtils;

import javax.swing.*;
import java.awt.*;
import java.util.UUID;

public class RegistrationFrame extends JFrame {

    private final DataStore store;
    private final FileDataManager dataManager;

    private JTextField nameField, emailField, phoneField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<UserRole> roleCombo;

    public RegistrationFrame(DataStore store, FileDataManager dataManager) {
        super("Register New Account");
        this.store = store;
        this.dataManager = dataManager;

        initUI();
    }

    private void initUI() {
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(7, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();
        roleCombo = new JComboBox<>(UserRole.values());

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);

        panel.add(new JLabel("Register As:"));
        panel.add(roleCombo);

        JButton registerBtn = new JButton("Create Account");
        registerBtn.addActionListener(e -> registerUser());
        panel.add(registerBtn);

        add(panel);
    }

    private void registerUser() {
        try {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            UserRole role = (UserRole) roleCombo.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                throw new Exception("All fields are required.");
            }

            if (!ValidationUtils.isValidEmail(email)) {
                throw new Exception("Invalid email format.");
            }

            if (!ValidationUtils.isValidPhone(phone)) {
                throw new Exception("Phone must be 10 digits.");
            }

            if (!password.equals(confirmPassword)) {
                throw new Exception("Passwords do not match.");
            }

            if (store.getUsers().containsKey(email)) {
                throw new Exception("Email already registered.");
            }

            // Create unique ID
            String id = UUID.randomUUID().toString();

            User newUser;
            if (role == UserRole.ADMIN) {
                newUser = new Admin(id, name, email, phone, password);
            } else {
                newUser = new User(id, name, email, phone, password, UserRole.USER);
            }

            store.getUsers().put(email, newUser);
            dataManager.saveData(store);

            JOptionPane.showMessageDialog(this, 
                "Account created successfully! You may now login.");

            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                ex.getMessage(), 
                "Registration Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
