package app.starters.kcal.security;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import lombok.AllArgsConstructor;

@RequestScoped
@AllArgsConstructor
public class UserIdentity {

    final SecurityIdentity securityIdentity;

    public String getName() {
        return securityIdentity.getPrincipal().getName();
    }

    public boolean isGuest() {
        return securityIdentity.getRoles().contains(RoleConstants.GUEST);
    }
}
