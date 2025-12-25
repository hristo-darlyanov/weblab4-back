package hristo.bg.auth;

import hristo.bg.config.AppConfig;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
@Priority(Priorities.AUTHENTICATION)
public final class JwtAuthFilter implements ContainerRequestFilter {

    private final JwtService jwt = new JwtService(AppConfig.load());

    @Override
    public void filter(ContainerRequestContext ctx) {
        String path = ctx.getUriInfo().getPath();

        if (path.equals("api/auth/login") || path.equals("api/auth/register")) return;
        if (path.equals("api/auth/logout")) return;

        String h = ctx.getHeaderString("Authorization");
        if (h == null || !h.startsWith("Bearer ")) {
            ctx.abortWith(Response.status(401).entity("Missing Bearer token").build());
            return;
        }

        String token = h.substring("Bearer ".length()).trim();
        try {
            var decoded = jwt.verify(token);
            Role role = Role.fromString(jwt.role(decoded));
            ctx.setProperty("auth", new AuthContext(jwt.uid(decoded), jwt.login(decoded), role));
        } catch (Exception e) {
            ctx.abortWith(Response.status(401).entity("Invalid token").build());
        }
    }
}
