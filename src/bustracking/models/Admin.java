package bustracking.models;

public class Admin extends User {

    public Admin(String id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password, UserRole.ADMIN);
    }

    @Override
    public String displayInfo() {
        return "Admin: " + getName() + " (" + getEmail() + ")";
    }
}
