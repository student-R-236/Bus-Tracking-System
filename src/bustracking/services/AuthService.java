package bustracking.services;

import bustracking.models.User;
import bustracking.exceptions.InvalidCredentialsException;

public interface AuthService {
    User login(String email, String password) throws InvalidCredentialsException;
}
