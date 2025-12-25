package hristo.bg.db;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;

public final class AllowanceDao {
    private final DataSource ds;

    public AllowanceDao(DataSource ds) { this.ds = ds; }

    public int extraForDay(long uid, LocalDate day) {
        String sql = "SELECT extra FROM daily_allowance WHERE user_id=? AND day=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, uid);
            ps.setDate(2, Date.valueOf(day));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void addExtra(long uid, LocalDate day, int delta) {
        String sql = """
            INSERT INTO daily_allowance(user_id, day, extra)
            VALUES (?, ?, ?)
            ON CONFLICT (user_id, day)
            DO UPDATE SET extra = daily_allowance.extra + EXCLUDED.extra
        """;
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, uid);
            ps.setDate(2, Date.valueOf(day));
            ps.setInt(3, delta);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
