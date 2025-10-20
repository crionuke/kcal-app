package app.starters.kcal.security;

import app.starters.kcal.client.GuestApiClient;
import app.starters.schema.core.guest.GuestDto;
import app.starters.schema.core.guest.NewGuest;
import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.AuthenticationRequest;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.quarkus.vertx.http.runtime.security.HttpCredentialTransport;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import io.vertx.core.http.Cookie;
import io.vertx.core.http.CookieSameSite;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.HttpHeaders;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.ZoneId;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Alternative
@Priority(1)
@ApplicationScoped
public class AnonymousAuthenticationMechanism implements HttpAuthenticationMechanism {

    private static final String PRINCIPAL = "Guest";

    final CookieSignatureService signatureService;
    final GuestApiClient guestApiClient;
    final AnonymousAuthConfig config;

    public AnonymousAuthenticationMechanism(final CookieSignatureService signatureService,
                                            @RestClient final GuestApiClient guestApiClient,
                                            final AnonymousAuthConfig config) {
        this.signatureService = signatureService;
        this.guestApiClient = guestApiClient;
        this.config = config;
    }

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

        final var uid = Optional.ofNullable(getUidFromCookie(context))
                .orElseGet(() -> {
                    final var newUid = UUID.randomUUID().toString();
                    log.info("Generated new anonymous uid: {}", newUid);

                    final var cookieName = config.cookie().name();
                    final var maxAge = config.cookie().maxAge();
                    final var secure = config.cookie().secure();
                    final var signedCookie = signatureService.sign(newUid);
                    final var cookie = Cookie.cookie(cookieName, signedCookie)
                            .setMaxAge(maxAge)
                            .setPath("/")
                            .setHttpOnly(true)
                            .setSecure(secure)
                            .setSameSite(CookieSameSite.LAX);

                    context.response().addCookie(cookie);

                    return newUid;
                });

        return Uni.createFrom().item(() -> {
                    try {
                        final var request = new NewGuest();
                        request.uid = uid;
                        request.timezone = ZoneId.systemDefault();
                        return guestApiClient.create(request);
                    } catch (WebApplicationException e) {
                        return guestApiClient.get(uid);
                    }
                })
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool())
                .map(this::createGuestIdentity);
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

    String getUidFromCookie(final RoutingContext context) {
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

    SecurityIdentity createGuestIdentity(final GuestDto guest) {
        return QuarkusSecurityIdentity.builder()
                .setPrincipal(() -> PRINCIPAL + guest.id)
                .addRole(RoleConstants.GUEST)
                .addAttribute(AttributeConstants.TIMEZONE, guest.timezone)
                .build();
    }
}
