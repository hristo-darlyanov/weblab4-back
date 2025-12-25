package hristo.bg.auth;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public final class Unauthorized extends WebApplicationException {
    public Unauthorized() {
        super(Response.status(401).entity("Unauthorized").build());
    }
}
