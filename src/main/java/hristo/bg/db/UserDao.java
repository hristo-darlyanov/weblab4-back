package hristo.bg.db;

import hristo.bg.model.User;

import javax.sql.DataSource;
import java.sql.*;

public final class UserDao {
    private final DataSource ds;

    public UserDao(DataSource ds) {
        this.ds = ds;
    }

    public User findByLogin(String login) {
        String sql = "select id, login, password_hash from users where login = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new User(rs.getLong("id"), rs.getString("login"), rs.getString("password_hash"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public long create(String login, String passwordHash) {
        String sql = "insert into users(login, password_hash) values(?, ?) returning id";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
