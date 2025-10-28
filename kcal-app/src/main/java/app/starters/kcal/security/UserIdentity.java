package app.starters.kcal.security;

import app.starters.kcal.guest.GuestContext;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneId;

@Slf4j
@RequestScoped
@AllArgsConstructor
public class UserIdentity {

    final SecurityIdentity securityIdentity;
    final GuestContext guestContext;

    public SecurityIdentity getSecurityIdentity() {
        return securityIdentity;
    }

    public GuestContext getGuestContext() {
        return guestContext;
    }

    public String getUserId() {
        if (securityIdentity.isAnonymous()) {
            return guestContext.get().uid();
        } else {
            return securityIdentity.getAttribute(AttributeConstants.USER_ID);
        }
    }

    public String getUsername() {
        if (securityIdentity.isAnonymous()) {
            return guestContext.get().username();
        } else {
            return securityIdentity.getAttribute(AttributeConstants.USERNAME);
        }
    }

    public ZoneId getZone() {
        if (securityIdentity.isAnonymous()) {
            return guestContext.get().timezone();
        } else {
            return securityIdentity.getAttribute(AttributeConstants.TIMEZONE);
        }
    }

    public boolean isGuest() {
        return securityIdentity.isAnonymous();
    }
}
