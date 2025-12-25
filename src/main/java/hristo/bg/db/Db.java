package hristo.bg.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import hristo.bg.config.AppConfig;

import javax.sql.DataSource;

public final class Db {
    private static HikariDataSource ds;

    public static void init(AppConfig cfg) {
        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl(cfg.dbUrl);
        hc.setUsername(cfg.dbUser);
        hc.setPassword(cfg.dbPassword);
        hc.setMaximumPoolSize(10);
        hc.setPoolName("lab4-pool");
        ds = new HikariDataSource(hc);
    }

    public static DataSource ds() {
        if (ds == null) throw new IllegalStateException("Db not initialized");
        return ds;
    }
}
