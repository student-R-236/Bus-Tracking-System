package bustracking.services;

import bustracking.data.DataStore;
import bustracking.exceptions.InvalidCredentialsException;
import bustracking.models.User;

public class AuthServiceImpl implements AuthService {

    private final DataStore store;

    public AuthServiceImpl(DataStore store) {
        this.store = store;
    }

    @Override
    public User login(String email, String password) throws InvalidCredentialsException {
        User u = store.getUsers().get(email);

        if (u == null || !u.getPassword().equals(password)) {
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        return u;
    }
}
