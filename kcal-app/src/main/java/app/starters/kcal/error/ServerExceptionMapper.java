package app.starters.kcal.error;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

@Slf4j
@Provider
public class ServerExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(final Exception e) {
        log.error("Unhandled exception occurred. {}", e.getMessage(), e);

        final var title = "Oops. An unexpected error occurred";
        final var message = "MdcId: " + MDC.get("mdcId");

        final var uri = UriBuilder.fromPath("/kcal/error")
                .queryParam("title", title)
                .queryParam("message", message)
                .build();

        return Response.seeOther(uri).build();
    }
}
