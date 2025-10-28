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
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.ClientWebApplicationException;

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

        final var guestUid = getGuestUid(requestContext);
        if (guestUid != null) {
            guest = getGuest(guestUid);
        } else {
            if (!securityIdentity.isAnonymous()) {
                return;
            }

            guest = createGuest();
        }

        guestContext.set(new GuestContext.Context.ContextBuilder()
                .uid(guest.uid)
                .username("Guest")
                .timezone(guest.timezone)
                .build());
    }

    @Override
    public void filter(final ContainerRequestContext requestContext,
                       final ContainerResponseContext responseContext) throws IOException {
        final var context = guestContext.get();
        if (context != null && !context.uid().equals(getGuestUid(requestContext))) {
            final var guestCookie = guestService.createGuestCookie(context.uid());
            responseContext.getHeaders().add(HttpHeaders.SET_COOKIE, guestCookie);
        }
    }

    Cookie getCookie(final ContainerRequestContext requestContext) {
        final var requestCookies = requestContext.getCookies();
        return requestCookies.get(guestsConfig.cookie().name());
    }

    String getGuestUid(final ContainerRequestContext requestContext) {
        final var cookie = getCookie(requestContext);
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

    GuestDto getGuest(final String uid) {
        try {
            return guestApiClient.get(uid);
        } catch (ClientWebApplicationException e) {
            if (e.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                log.info("No guest found for the provided uid: {}", uid);
                return createGuest();
            } else {
                throw e;
            }
        }
    }

    GuestDto createGuest() {
        final var newUid = UUID.randomUUID().toString();
        log.info("Generated new guests uid: {}", newUid);

        final var newGuest = new NewGuest();
        newGuest.uid = newUid;
        newGuest.timezone = ZoneId.systemDefault();
        return guestApiClient.create(newGuest);
    }
}
