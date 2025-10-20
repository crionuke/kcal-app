package app.starters.kcal.security;

import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.AuthenticationRequest;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.quarkus.vertx.http.runtime.security.HttpCredentialTransport;
import io.smallrye.mutiny.Uni;
import io.vertx.core.http.Cookie;
import io.vertx.core.http.CookieSameSite;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.ws.rs.core.HttpHeaders;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Alternative
@Priority(1)
@ApplicationScoped
@AllArgsConstructor
public class AnonymousAuthenticationMechanism implements HttpAuthenticationMechanism {

    private static final String ANONYMOUS_PREFIX = "anonymous-";

    final CookieSignatureService signatureService;
    final AnonymousAuthConfig config;

    @Override
    public Uni<SecurityIdentity> authenticate(final RoutingContext context,
                                              final IdentityProviderManager identityProviderManager) {
        if (!config.enabled()) {
            return Uni.createFrom().nullItem();
        }

        if (hasAuthentication(context)) {
            log.debug("OIDC authentication detected, skipping anonymous auth");
            return Uni.createFrom().nullItem();
        }

        final var userId = Optional.ofNullable(getUserIdFromCookie(context))
                .orElseGet(() -> {
                    final var newUserId = UUID.randomUUID().toString();
                    log.info("Generated new anonymous userId: {}", newUserId);

                    final var cookieName = config.cookie().name();
                    final var maxAge = config.cookie().maxAge();
                    final var signedCookie = signatureService.sign(newUserId);
                    final var cookie = Cookie.cookie(cookieName, signedCookie)
                            .setMaxAge(maxAge)
                            .setPath("/")
                            .setHttpOnly(true)
                            .setSameSite(CookieSameSite.LAX);

                    context.response().addCookie(cookie);

                    return newUserId;
                });

        final var identity = QuarkusSecurityIdentity.builder()
                .setPrincipal(() -> ANONYMOUS_PREFIX + userId)
                .addRole(RoleConstants.ANONYMOUS)
                .build();

        return Uni.createFrom().item(identity);
    }

    @Override
    public Uni<ChallengeData> getChallenge(RoutingContext context) {
        return Uni.createFrom().nullItem();
    }

    @Override
    public Set<Class<? extends AuthenticationRequest>> getCredentialTypes() {
        return Collections.emptySet();
    }

    @Override
    public Uni<HttpCredentialTransport> getCredentialTransport(RoutingContext context) {
        return Uni.createFrom().nullItem();
    }

    private boolean hasAuthentication(final RoutingContext context) {
        final var authHeader = context.request().getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null) {
            return true;
        }

        final var qSession = context.request().getCookie("q_session");
        return qSession != null;
    }

    String getUserIdFromCookie(final RoutingContext context) {
        final var cookie = context.request().getCookie(config.cookie().name());
        if (cookie == null) {
            return null;
        }

        final var signedValue = cookie.getValue();
        try {
            return signatureService.verify(signedValue);
        } catch (IllegalArgumentException e) {
            log.warn("Failed to verify cookie. {}", e.getMessage());
            return null;
        }
    }
}
