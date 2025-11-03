package app.starters.kcal.config;

import app.starters.kcal.security.UserIdentity;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Provider
@RequestScoped
@Priority(100)
@AllArgsConstructor
public class MdcFilter implements ContainerRequestFilter, ContainerResponseFilter {

    final UserIdentity userIdentity;

    @Override
    public void filter(final ContainerRequestContext requestContext) throws IOException {
        final var xRequestId = requestContext.getHeaderString("X-Request-ID");
        final var requestId = requestContext.getHeaderString("Request-ID");

        final String mdcId;
        if (requestId != null) {
            mdcId = requestId;
        } else if (xRequestId != null) {
            mdcId = xRequestId;
        } else {
            mdcId = UUID.randomUUID().toString();
        }

        MDC.put("mdcId", mdcId);
    }

    @Override
    public void filter(final ContainerRequestContext requestContext,
                       final ContainerResponseContext responseContext)
            throws IOException {
        MDC.clear();
    }
}
