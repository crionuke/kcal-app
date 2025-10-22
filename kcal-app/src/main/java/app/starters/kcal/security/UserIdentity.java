package app.starters.kcal.security;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import lombok.AllArgsConstructor;

import java.time.ZoneId;

@RequestScoped
@AllArgsConstructor
public class UserIdentity {

    final SecurityIdentity securityIdentity;

    public String getUserId() {
        return securityIdentity.getPrincipal().getName();
    }

    public String getUsername() {
        return securityIdentity.getAttribute(AttributeConstants.USERNAME);
    }

    public ZoneId getZone() {
        return securityIdentity.getAttribute(AttributeConstants.TIMEZONE);
    }

    public boolean isGuest() {
        return securityIdentity.getRoles().contains(RoleConstants.GUEST);
    }
}
