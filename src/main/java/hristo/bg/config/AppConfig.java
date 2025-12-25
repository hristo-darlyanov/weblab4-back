package hristo.bg.config;

import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {
    public final int port;
    public final String dbUrl;
    public final String dbUser;
    public final String dbPassword;
    public final String corsAllowedOrigin;
    public final String jwtSecret;
    public final String jwtIssuer;
    public final long jwtTtlSeconds;

    public AppConfig(int port, String dbUrl, String dbUser, String dbPassword, String corsAllowedOrigin, String jwtSecret, String jwtIssuer, long jwtTtlSeconds) {
        this.port = port;
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        this.corsAllowedOrigin = corsAllowedOrigin;
        this.jwtSecret = jwtSecret;
        this.jwtIssuer = jwtIssuer;
        this.jwtTtlSeconds = jwtTtlSeconds;
    }


    public static AppConfig load() {
        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is == null) throw new IllegalStateException("application.properties not found");
            Properties p = new Properties();
            p.load(is);

            int port = Integer.parseInt(p.getProperty("server.port", "8080"));
            String dbUrl = must(p, "db.url");
            String dbUser = must(p, "db.user");
            String dbPassword = must(p, "db.password");
            String cors = p.getProperty("cors.allowedOrigin", "http://localhost:5173");
            String jwtSecret = must(p, "jwt.secret");
            String jwtIssuer = p.getProperty("jwt.issuer", "weblab4");
            long jwtTtlSeconds = Long.parseLong(p.getProperty("jwt.ttlSeconds", "3600"));

            return new AppConfig(port, dbUrl, dbUser, dbPassword, cors, jwtSecret, jwtIssuer, jwtTtlSeconds);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String must(Properties p, String key) {
        String v = p.getProperty(key);
        if (v == null || v.isBlank()) throw new IllegalStateException("Missing property: " + key);
        return v;
    }
}
