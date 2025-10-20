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
import org.jboss.logging.Logger;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

/**
 * Custom authentication mechanism for anonymous users using signed cookies.
 * This mechanism runs with high priority but defers to OIDC when real authentication is present.
 */
@Alternative
@Priority(1)
@ApplicationScoped
public class AnonymousAuthenticationMechanism implements HttpAuthenticationMechanism {

    private static final Logger LOG = Logger.getLogger(AnonymousAuthenticationMechanism.class);
    private static final String ANONYMOUS_ROLE = "anonymous";
    private static final String ANONYMOUS_PREFIX = "anonymous-";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String COOKIE_HEADER = "Cookie";

    @Inject
    AnonymousAuthConfig config;

    @Inject
    CookieSignatureService signatureService;

    @Override
    public Uni<SecurityIdentity> authenticate(RoutingContext context, IdentityProviderManager identityProviderManager) {
        // Skip if anonymous auth is not enabled
        if (!config.enabled()) {
            return Uni.createFrom().nullItem();
        }

        // Skip if real OIDC authentication is present (Authorization header or OIDC cookie)
        if (hasOidcAuthentication(context)) {
            LOG.debug("OIDC authentication detected, skipping anonymous auth");
            return Uni.createFrom().nullItem();
        }

        // Try to get anonymous user ID from cookie
        String userId = getUserIdFromCookie(context);

        if (userId == null) {
            // Generate new anonymous user ID
            userId = UUID.randomUUID().toString();
            LOG.debugf("Generated new anonymous user ID: %s", userId);
        } else {
            LOG.debugf("Found existing anonymous user ID: %s", userId);
        }

        // Create signed cookie
        String signedCookie = signatureService.sign(userId);

        // Set cookie in response
        String cookieValue = String.format("%s=%s; Max-Age=%d; Path=/; HttpOnly; SameSite=Lax",
                config.cookie().name(),
                signedCookie,
                config.cookie().maxAge());
        context.response().headers().add("Set-Cookie", cookieValue);

        // Create anonymous security identity
        SecurityIdentity identity = io.quarkus.security.identity.SecurityIdentity.builder()
                .setPrincipal(() -> ANONYMOUS_PREFIX + userId)
                .addRole(ANONYMOUS_ROLE)
                .build();

        return Uni.createFrom().item(identity);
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

    /**
     * Checks if OIDC authentication is present in the request.
     */
    private boolean hasOidcAuthentication(RoutingContext context) {
        // Check for Authorization header (Bearer token)
        String authHeader = context.request().getHeader(AUTHORIZATION_HEADER);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return true;
        }

        // Check for OIDC session cookie (q_session)
        String cookieHeader = context.request().getHeader(COOKIE_HEADER);
        if (cookieHeader != null && cookieHeader.contains("q_session=")) {
            return true;
        }

        return false;
    }

    /**
     * Extracts and verifies the anonymous user ID from the cookie.
     */
    private String getUserIdFromCookie(RoutingContext context) {
        String cookieHeader = context.request().getHeader(COOKIE_HEADER);
        if (cookieHeader == null) {
            return null;
        }

        String cookieName = config.cookie().name();
        String[] cookies = cookieHeader.split(";\\s*");

        for (String cookie : cookies) {
            if (cookie.startsWith(cookieName + "=")) {
                String signedValue = cookie.substring(cookieName.length() + 1);
                try {
                    return signatureService.verify(signedValue);
                } catch (IllegalArgumentException e) {
                    LOG.warnf("Invalid cookie signature: %s", e.getMessage());
                    return null;
                }
            }
        }

        return null;
    }
}
