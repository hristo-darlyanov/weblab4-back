package hristo.bg.resource;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {

    public record ErrorResponse(String error) {}

    @Override
    public Response toResponse(BadRequestException e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) msg = "Bad request";
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(msg))
                .build();
    }
}
