package app.starters.kcal.config;

import app.starters.kcal.security.UserIdentity;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.io.IOException;

@Slf4j
@Provider
@RequestScoped
@Priority(300)
@AllArgsConstructor
public class UserFilter implements ContainerRequestFilter {

    final UserIdentity userIdentity;
    final AppConfig appConfig;

    @Override
    public void filter(final ContainerRequestContext requestContext) throws IOException {
        MDC.put("user", userIdentity.getUsername());
        log.info("Requested, {}", requestContext.getUriInfo().getRequestUri().toString());

        if (appConfig.logHeaders()) {
            log.info("Headers, {}", requestContext.getHeaders());
        }
    }
}
