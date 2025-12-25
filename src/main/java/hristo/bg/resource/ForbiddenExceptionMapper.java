package hristo.bg.resource;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class ForbiddenExceptionMapper implements ExceptionMapper<ForbiddenException> {

    public record ErrorResponse(String error) {}

    @Override
    public Response toResponse(ForbiddenException e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) msg = "Forbidden";
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(msg))
                .build();
    }
}
