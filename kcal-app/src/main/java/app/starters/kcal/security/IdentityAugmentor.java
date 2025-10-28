package app.starters.kcal.security;

import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.time.ZoneId;

@ApplicationScoped
@AllArgsConstructor
public class IdentityAugmentor implements SecurityIdentityAugmentor {

    @Override
    public Uni<SecurityIdentity> augment(final SecurityIdentity securityIdentity,
                                         final AuthenticationRequestContext context) {
        if (securityIdentity.getPrincipal() instanceof JsonWebToken jsonWebToken) {
            final var userId = jsonWebToken.getSubject();
            final var username = jsonWebToken.getClaim(Claims.preferred_username);

            final var builder = QuarkusSecurityIdentity.builder(securityIdentity);
            builder.addAttribute(AttributeConstants.USER_ID, userId);
            builder.addAttribute(AttributeConstants.USERNAME, username);
            builder.addAttribute(AttributeConstants.TIMEZONE, ZoneId.systemDefault());
            return Uni.createFrom().item(builder.build());
        } else {
            return Uni.createFrom().item(securityIdentity);
        }
    }
}
