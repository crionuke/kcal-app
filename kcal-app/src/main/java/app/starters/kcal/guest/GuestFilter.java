package app.starters.kcal.guest;

import app.starters.kcal.client.GuestApiClient;
import app.starters.schema.core.guest.GuestDto;
import app.starters.schema.core.guest.NewGuest;
import io.quarkus.security.identity.SecurityIdentity;
import io.vertx.core.http.Cookie;
import io.vertx.core.http.CookieSameSite;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.RequestScoped;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@RequestScoped
public class GuestFilter {

    final SecurityIdentity securityIdentity;
    final GuestApiClient guestApiClient;
    final GuestService guestService;
    final GuestsConfig guestsConfig;
    final GuestContext guestContext;

    public GuestFilter(@RestClient final GuestApiClient guestApiClient,
                       final SecurityIdentity securityIdentity,
                       final GuestService guestService,
                       final GuestsConfig guestsConfig,
                       final GuestContext guestContext) {
        this.guestService = guestService;
        this.securityIdentity = securityIdentity;
        this.guestApiClient = guestApiClient;
        this.guestsConfig = guestsConfig;
        this.guestContext = guestContext;
    }

    @ServerRequestFilter
    public void filter(final RoutingContext routingContext) {
        if (!guestsConfig.enabled()) {
            return;
        }

        if (!securityIdentity.isAnonymous()) {
            return;
        }

        final GuestDto guest;

        final var guestUid = getGuestUid(routingContext.request());
        if (guestUid != null) {
            guest = guestApiClient.get(guestUid);
        } else {
            final var newUid = UUID.randomUUID().toString();
            log.info("Generated new guests uid: {}", newUid);

            final var newGuest = new NewGuest();
            newGuest.uid = newUid;
            newGuest.timezone = ZoneId.systemDefault();
            guest = guestApiClient.create(newGuest);

            final var cookieName = guestsConfig.cookie().name();
            final var maxAge = guestsConfig.cookie().maxAge();
            final var secure = guestsConfig.cookie().secure();
            final var signedCookie = guestService.signCookie(newUid);
            final var cookie = Cookie.cookie(cookieName, signedCookie)
                    .setMaxAge(maxAge)
                    .setPath("/")
                    .setHttpOnly(true)
                    .setSecure(secure)
                    .setSameSite(CookieSameSite.LAX);

            routingContext.response().addCookie(cookie);
        }

        guestContext.set(new GuestContext.Context.ContextBuilder()
                .uid(guest.uid)
                .username("Guest" + guest.id)
                .timezone(guest.timezone)
                .build());
    }

    String getGuestUid(final HttpServerRequest request) {
        final var cookie = request.getCookie(guestsConfig.cookie().name());
        if (cookie == null) {
            return null;
        }

        final var signedValue = cookie.getValue();
        try {
            return guestService.verifyCookie(signedValue);
        } catch (IllegalArgumentException e) {
            log.warn("Failed to verify cookie. {}", e.getMessage());
            return null;
        }
    }
}
