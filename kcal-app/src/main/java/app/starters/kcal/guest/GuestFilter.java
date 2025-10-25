package app.starters.kcal.guest;

import app.starters.kcal.client.GuestApiClient;
import app.starters.schema.core.guest.GuestDto;
import app.starters.schema.core.guest.NewGuest;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.io.IOException;
import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@RequestScoped
@Provider
public class GuestFilter implements ContainerRequestFilter, ContainerResponseFilter {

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

    @Override
    public void filter(final ContainerRequestContext requestContext) throws IOException {
        if (!guestsConfig.enabled()) {
            return;
        }

        final GuestDto guest;
        final boolean newlyCreated;

        final var guestUid = getGuestUid(requestContext);
        if (guestUid != null) {
            guest = guestApiClient.get(guestUid);
            newlyCreated = false;
        } else {
            if (!securityIdentity.isAnonymous()) {
                return;
            }

            final var newUid = UUID.randomUUID().toString();
            log.info("Generated new guests uid: {}", newUid);

            final var newGuest = new NewGuest();
            newGuest.uid = newUid;
            newGuest.timezone = ZoneId.systemDefault();
            guest = guestApiClient.create(newGuest);
            newlyCreated = true;
        }

        guestContext.set(new GuestContext.Context.ContextBuilder()
                .uid(guest.uid)
                .username("Guest")
                .timezone(guest.timezone)
                .newlyCreated(newlyCreated)
                .build());
    }

    @Override
    public void filter(final ContainerRequestContext requestContext,
                       final ContainerResponseContext responseContext) throws IOException {
        final var context = guestContext.get();
        if (context != null && context.newlyCreated()) {
            final var guestCookie = guestService.createGuestCookie(context.uid());
            responseContext.getHeaders().add(HttpHeaders.SET_COOKIE, guestCookie);
        }
    }

    String getGuestUid(final ContainerRequestContext requestContext) {
        final var requestCookies = requestContext.getCookies();

        final var cookie = requestCookies.get(guestsConfig.cookie().name());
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
