package app.starters.kcal.security;

import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.AuthenticationRequest;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.quarkus.vertx.http.runtime.security.HttpCredentialTransport;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Alternative
@Priority(1)
@ApplicationScoped
public class AnonymousAuthenticationMechanism implements HttpAuthenticationMechanism {
    private static final String ANONYMOUS_ROLE = "anonymous";
    private static final String ANONYMOUS_PREFIX = "anonymous-";
    private static final String AUTHORIZATION_HEADER = "Authorization";

    @Inject
    AnonymousAuthConfig config;

    @Inject
    CookieSignatureService signatureService;

    @Override
    public Uni<SecurityIdentity> authenticate(RoutingContext context, IdentityProviderManager identityProviderManager) {
        if (!config.enabled()) {
            return Uni.createFrom().nullItem();
        }

        if (hasOidcAuthentication(context)) {
            log.info("OIDC authentication detected, skipping anonymous auth");
            return Uni.createFrom().nullItem();
        }

        final var userId = getUserIdFromCookie(context);

        if (userId == null) {
            final var newUserId = UUID.randomUUID().toString();
            log.info("Generated new anonymous user ID: {}", newUserId);

            final var signedCookie = signatureService.sign(newUserId);
            final var cookieValue = String.format("%s=%s; Max-Age=%d; Path=/; HttpOnly; SameSite=Lax",
                    config.cookie().name(),
                    signedCookie,
                    config.cookie().maxAge());
            context.response().headers().add("Set-Cookie", cookieValue);

            final var identity = io.quarkus.security.identity.SecurityIdentity.builder()
                    .setPrincipal(() -> ANONYMOUS_PREFIX + newUserId)
                    .addRole(ANONYMOUS_ROLE)
                    .build();

            return Uni.createFrom().item(identity);
        } else {
            log.info("Found existing anonymous user ID: {}", userId);

            final var identity = io.quarkus.security.identity.SecurityIdentity.builder()
                    .setPrincipal(() -> ANONYMOUS_PREFIX + userId)
                    .addRole(ANONYMOUS_ROLE)
                    .build();

            return Uni.createFrom().item(identity);
        }
    }

    @Override
    public Uni<ChallengeData> getChallenge(RoutingContext context) {
        // No challenge for anonymous auth - we always create an identity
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

    private boolean hasOidcAuthentication(RoutingContext context) {
        final var authHeader = context.request().getHeader(AUTHORIZATION_HEADER);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return true;
        }

        final var oidcCookie = context.request().getCookie("q_session");
        return oidcCookie != null;
    }

    private String getUserIdFromCookie(RoutingContext context) {
        final var cookie = context.request().getCookie(config.cookie().name());
        if (cookie == null) {
            return null;
        }

        final var signedValue = cookie.getValue();
        try {
            return signatureService.verify(signedValue);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid cookie signature: {}", e.getMessage());
            return null;
        }
    }
}
