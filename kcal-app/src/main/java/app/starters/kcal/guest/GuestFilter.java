package app.starters.kcal.guest;

import app.starters.schema.kcal.guest.GuestDto;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.io.IOException;
import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@Provider
@Priority(200)
@RequestScoped
public class GuestFilter implements ContainerRequestFilter, ContainerResponseFilter {

    final SecurityIdentity securityIdentity;
    final GuestService guestService;
    final GuestCookieService guestCookieService;
    final GuestConfig guestConfig;
    final GuestContext guestContext;

    public GuestFilter(final SecurityIdentity securityIdentity,
                       final GuestService guestService,
                       final GuestCookieService guestCookieService,
                       final GuestConfig guestConfig,
                       final GuestContext guestContext) {
        this.securityIdentity = securityIdentity;
        this.guestService = guestService;
        this.guestCookieService = guestCookieService;
        this.guestConfig = guestConfig;
        this.guestContext = guestContext;
    }

    @Override
    public void filter(final ContainerRequestContext requestContext) throws IOException {
        if (!guestConfig.enabled()) {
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
                .username("Guest" + guest.id)
                .timezone(guest.timezone)
                .build());
    }

    @Override
    public void filter(final ContainerRequestContext requestContext,
                       final ContainerResponseContext responseContext) throws IOException {
        final var context = guestContext.get();
        if (context != null && !context.uid().equals(getGuestUid(requestContext))) {
            final var guestCookie = guestCookieService.createGuestCookie(context.uid());
            responseContext.getHeaders().add(HttpHeaders.SET_COOKIE, guestCookie);
        }
    }

    Cookie getCookie(final ContainerRequestContext requestContext) {
        final var requestCookies = requestContext.getCookies();
        return requestCookies.get(guestConfig.cookie().name());
    }

    String getGuestUid(final ContainerRequestContext requestContext) {
        final var cookie = getCookie(requestContext);
        if (cookie == null) {
            return null;
        }

        final var signedValue = cookie.getValue();
        try {
            return guestCookieService.verifyCookie(signedValue);
        } catch (IllegalArgumentException e) {
            log.warn("Failed to verify cookie. {}", e.getMessage());
            return null;
        }
    }

    GuestDto getGuest(final String uid) {
        try {
            return guestService.getByUid(uid).toDto();
        } catch (GuestNotFound e) {
            log.info("No guest found for the provided uid: {}", uid);
            return createGuest();
        }
    }

    GuestDto createGuest() {
        final var newUid = UUID.randomUUID().toString();
        log.info("Generated new guests uid: {}", newUid);
        return guestService.create(newUid, ZoneId.systemDefault()).toDto();
    }
}
