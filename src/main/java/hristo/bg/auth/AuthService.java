package hristo.bg.auth;

import hristo.bg.db.UserDao;
import hristo.bg.model.User;
import org.mindrot.jbcrypt.BCrypt;

public final class AuthService {
    private final UserDao users;

    public AuthService(UserDao users) {
        this.users = users;
    }

    public User authenticate(String login, String password) {
        if (login == null || login.isBlank() || password == null) return null;
        User u = users.findByLogin(login);
        if (u == null) return null;
        return BCrypt.checkpw(password, u.passwordHash()) ? u : null;
    }
}
