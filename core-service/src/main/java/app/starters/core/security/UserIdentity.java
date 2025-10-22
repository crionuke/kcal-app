package app.starters.core.security;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import lombok.AllArgsConstructor;

@RequestScoped
@AllArgsConstructor
public class UserIdentity {

    final SecurityIdentity securityIdentity;

    public String getUserId() {
        return securityIdentity.getPrincipal().getName();
    }

    public boolean isStartersApp() {
        return securityIdentity.getRoles().contains(RoleConstants.STARTERS_APP);
    }
}
