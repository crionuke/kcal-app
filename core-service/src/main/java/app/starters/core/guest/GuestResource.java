package app.starters.core.guest;

import app.starters.core.security.RoleConstants;
import app.starters.core.security.UserIdentity;
import app.starters.schema.core.guest.GuestApi;
import app.starters.schema.core.guest.GuestDto;
import app.starters.schema.core.guest.NewGuest;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Path;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
@Path("/api/v1/guests")
public class GuestResource implements GuestApi {

    final UserIdentity userIdentity;
    final GuestService guestService;

    @Override
    @RolesAllowed(RoleConstants.STARTERS_APP)
    public GuestDto create(final NewGuest request) {
        log.info("{}", userIdentity.getName());
        return guestService.create(request.uid, request.timezone, userIdentity.getName())
                .toDto();
    }

    @Override
    @RolesAllowed(RoleConstants.STARTERS_APP)
    public GuestDto get(final String uid) {
        log.info("{}", userIdentity.getName());
        return guestService.getByUid(uid).toDto();
    }
}
