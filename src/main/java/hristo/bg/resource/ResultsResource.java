package hristo.bg.resource;

import hristo.bg.auth.AuthContext;
import hristo.bg.db.AllowanceDao;
import hristo.bg.db.Db;
import hristo.bg.db.ResultDao;
import hristo.bg.model.ResultRow;
import hristo.bg.service.AreaCalculationService;

import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.time.Instant;
import java.util.List;

@Path("/api/results")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public final class ResultsResource {

    public record CheckRequest(double x, double y, double r) {}

    private final ResultDao results = new ResultDao(Db.ds());
    private final AllowanceDao allowance = new AllowanceDao(Db.ds());
    private final AreaCalculationService area = new AreaCalculationService();

    @GET
    public List<ResultRow> list(@Context ContainerRequestContext crc) {
        AuthContext auth = auth(crc);
        return results.listByUser(auth.uid());
    }

    @POST
    @Path("/check")
    public ResultRow check(CheckRequest req, @Context ContainerRequestContext crc) {
        AuthContext auth = auth(crc);

        if (req.x() < -4 || req.x() > 4) throw bad("X must be in [-4..4]");
        if (req.y() < -3 || req.y() > 3) throw bad("Y must be in [-3..3]");
        if (!inSet(req.r())) throw bad("R must be in {-4..4}");
        if (req.r() == 0) throw bad("R must not be 0");
        var today = java.time.LocalDate.now();
        int baseLimit = switch (auth.role()) {
            case FREE -> 5;
            case PREMIUM -> 10;
            case SUPER_PREMIUM -> 20;
        };

        int extra = allowance.extraForDay(auth.uid(), today);
        int used = results.countForDay(auth.uid(), today);

        if (used >= baseLimit + extra) throw bad("Daily limit reached");

        double rr = Math.abs(req.r());
        double xx = req.r() < 0 ? -req.x() : req.x();
        double yy = req.r() < 0 ? -req.y() : req.y();

        long t0 = System.nanoTime();
        boolean hit = area.isHit(xx, yy, rr);
        long us = (System.nanoTime() - t0) / 1_000;

        ResultRow row = new ResultRow(req.x(), req.y(), req.r(), hit, us, Instant.now());
        results.insert(auth.uid(), row);
        return row;
    }

    private static AuthContext auth(ContainerRequestContext crc) {
        AuthContext a = (AuthContext) crc.getProperty("auth");
        if (a == null) throw new WebApplicationException(401);
        return a;
    }

    private static boolean inSet(double v) {
        if (v != Math.rint(v)) return false;
        return v >= -4 && v <= 4;
    }

    private static BadRequestException bad(String msg) {
        return new BadRequestException(msg);
    }
}
