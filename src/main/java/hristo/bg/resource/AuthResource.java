package hristo.bg.resource;

import hristo.bg.auth.AuthContext;
import hristo.bg.auth.AuthService;
import hristo.bg.auth.JwtService;
import hristo.bg.config.AppConfig;
import hristo.bg.db.Db;
import hristo.bg.db.UserDao;
import hristo.bg.model.User;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public final class AuthResource {

    public record LoginRequest(String login, String password) {}
    public record ErrorResponse(String error) {}
    public record AuthResponse(String token, String login, String role) {}
    public record MeResponse(String login, String role) {}

    private final UserDao users;
    private final AuthService auth;
    private final JwtService jwt;

    public AuthResource() {
        this.users = new UserDao(Db.ds());
        this.auth = new AuthService(users);
        this.jwt = new JwtService(AppConfig.load());
    }

    @POST
    @Path("/login")
    public Response login(LoginRequest req) {
        User u = auth.authenticate(req.login(), req.password());
        if (u == null) {
            return Response.status(401).entity(new ErrorResponse("Bad credentials")).build();
        }

        String role = (u.role() == null || u.role().isBlank()) ? "FREE" : u.role();
        String token = jwt.issue(u.id(), u.login(), role);
        return Response.ok(new AuthResponse(token, u.login(), role)).build();
    }

    @POST
    @Path("/register")
    public Response register(LoginRequest req) {
        String login = req.login();
        String password = req.password();

        if (login == null || login.isBlank() || password == null || password.length() < 4) {
            return Response.status(400).entity(new ErrorResponse("Invalid login or password")).build();
        }

        if (users.findByLogin(login) != null) {
            return Response.status(409).entity(new ErrorResponse("User already exists")).build();
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt(10));
        long id = users.create(login, hash);

        String role = "FREE";
        String token = jwt.issue(id, login, role);
        return Response.ok(new AuthResponse(token, login, role)).build();
    }

    @GET
    @Path("/me")
    public Response me(@Context ContainerRequestContext crc) {
        AuthContext a = (AuthContext) crc.getProperty("auth");
        if (a == null) return Response.status(401).build();
        return Response.ok(new MeResponse(a.login(), a.role().name())).build();
    }

    @POST
    @Path("/logout")
    public Response logout() {
        return Response.noContent().build();
    }
}
