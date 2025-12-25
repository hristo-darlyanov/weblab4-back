package hristo.bg.db;

import hristo.bg.model.ResultRow;

import javax.sql.DataSource;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class ResultDao {
    private final DataSource ds;

    public ResultDao(DataSource ds) {
        this.ds = ds;
    }

    public void insert(long userId, ResultRow row) {
        String sql = """
                insert into results(user_id, x, y, r, hit, execution_time_ms, ts)
                values(?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setDouble(2, row.x());
            ps.setDouble(3, row.y());
            ps.setDouble(4, row.r());
            ps.setBoolean(5, row.hit());
            ps.setLong(6, row.executionTimeMs());
            ps.setTimestamp(7, Timestamp.from(row.timestamp()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ResultRow> listByUser(long userId) {
        String sql = """
                select x, y, r, hit, execution_time_ms, ts
                from results
                where user_id = ?
                order by ts desc
                """;
        List<ResultRow> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new ResultRow(
                            rs.getDouble("x"),
                            rs.getDouble("y"),
                            rs.getDouble("r"),
                            rs.getBoolean("hit"),
                            rs.getLong("execution_time_ms"),
                            rs.getTimestamp("ts").toInstant()
                    ));
                }
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
