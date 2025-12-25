package hristo.bg.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import hristo.bg.config.AppConfig;

import java.time.Instant;
import java.util.Date;

public final class JwtService {
    private final Algorithm alg;
    private final String issuer;
    private final long ttlSeconds;

    public JwtService(AppConfig cfg) {
        this.alg = Algorithm.HMAC256(cfg.jwtSecret);
        this.issuer = cfg.jwtIssuer;
        this.ttlSeconds = cfg.jwtTtlSeconds;
    }

    public String issue(long uid, String login, String role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(ttlSeconds);

        return JWT.create()
                .withIssuer(issuer)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(exp))
                .withClaim("uid", uid)
                .withClaim("login", login)
                .withClaim("role", role)
                .sign(alg);
    }

    public DecodedJWT verify(String token) {
        return JWT.require(alg)
                .withIssuer(issuer)
                .build()
                .verify(token);
    }

    public long uid(DecodedJWT jwt) {
        return jwt.getClaim("uid").asLong();
    }

    public String login(DecodedJWT jwt) {
        return jwt.getClaim("login").asString();
    }

    public String role(DecodedJWT jwt) {
        return jwt.getClaim("role").asString();
    }
}
