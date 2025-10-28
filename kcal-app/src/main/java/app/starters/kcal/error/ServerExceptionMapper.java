package app.starters.kcal.error;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Provider
public class ServerExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(final Exception exception) {
        log.error("Unhandled exception occurred", exception);

        final var title = exception.getClass().getSimpleName();
        final var message = exception.getMessage() != null ? exception.getMessage() : "An unexpected error occurred";

        final var uri = UriBuilder.fromPath("/kcal/error")
                .queryParam("title", title)
                .queryParam("message", message)
                .build();

        return Response.seeOther(uri).build();
    }
}
