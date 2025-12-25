package hristo.bg.resource;

import hristo.bg.auth.AuthContext;
import hristo.bg.auth.JwtService;
import hristo.bg.auth.Role;
import hristo.bg.config.AppConfig;
import hristo.bg.db.AllowanceDao;
import hristo.bg.db.Db;
import hristo.bg.db.ResultDao;
import hristo.bg.db.UserDao;

import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;

@Path("/api/premium")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public final class PremiumResource {

    public record PlanResponse(String role, int dailyLimit) {}
    public record UpgradeRequest(String role) {}
    public record AuthResponse(String token, String login, String role) {}
    public record StatusResponse(String role, int baseLimit, int extra, int used, int remaining) {}

    private final UserDao users = new UserDao(Db.ds());
    private final ResultDao results = new ResultDao(Db.ds());
    private final AllowanceDao allowance = new AllowanceDao(Db.ds());
    private final JwtService jwt = new JwtService(AppConfig.load());

    @GET
    @Path("/plans")
    public Response plans() {
        return Response.ok(new PlanResponse[]{
                new PlanResponse("FREE", 5),
                new PlanResponse("PREMIUM", 10),
                new PlanResponse("SUPER_PREMIUM", 20)
        }).build();
    }

    @POST
    @Path("/upgrade")
    public Response upgrade(UpgradeRequest req, @Context ContainerRequestContext crc) {
        AuthContext a = auth(crc);

        Role role = Role.fromString(req.role());
        users.setRole(a.uid(), role.name());

        String newToken = jwt.issue(a.uid(), a.login(), role.name());
        return Response.ok(new AuthResponse(newToken, a.login(), role.name())).build();
    }

    @POST
    @Path("/allowance/add3")
    public Response add3(@Context ContainerRequestContext crc) {
        AuthContext a = auth(crc);
        allowance.addExtra(a.uid(), LocalDate.now(), 3);
        return Response.noContent().build();
    }

    @GET
    @Path("/status")
    public Response status(@Context ContainerRequestContext crc) {
        AuthContext a = auth(crc);

        LocalDate today = LocalDate.now();

        int baseLimit = switch (a.role()) {
            case FREE -> 5;
            case PREMIUM -> 10;
            case SUPER_PREMIUM -> 20;
        };

        int extra = allowance.extraForDay(a.uid(), today);
        int used = results.countForDay(a.uid(), today);

        int remaining = Math.max(0, baseLimit + extra - used);
        return Response.ok(new StatusResponse(a.role().name(), baseLimit, extra, used, remaining)).build();
    }

    @GET
    @Path("/lounge")
    public Response lounge(@Context ContainerRequestContext crc) {
        AuthContext a = auth(crc);

        if (a.role() == Role.FREE) {
            throw new ForbiddenException("Premium Lounge доступен только для PREMIUM и SUPER_PREMIUM");
        }

        return Response.ok(new java.util.HashMap<String, Object>() {{
            put("message", "Добро пожаловать в Premium Lounge!");
            put("login", a.login());
            put("role", a.role().name());
        }}).build();
    }

    private static AuthContext auth(ContainerRequestContext crc) {
        AuthContext a = (AuthContext) crc.getProperty("auth");
        if (a == null) throw new WebApplicationException(401);
        return a;
    }
}
