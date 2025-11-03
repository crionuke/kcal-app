package app.starters.kcal.page.mergeGuest;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.guest.GuestCookieService;
import app.starters.kcal.guest.GuestService;
import app.starters.kcal.product.ProductService;
import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/merge-guest")
public class MergeGuestPage {

    final MergeGuestService mergeGuestService;
    final ProductService productService;
    final RecordService recordService;
    final GuestService guestService;
    final GuestCookieService guestCookieService;
    final UserIdentity userIdentity;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance mergeGuest(final MergeGuestData data);
    }

    @GET
    @Authenticated
    @Produces(MediaType.TEXT_HTML)
    public Response get() {
        final var guestContext = userIdentity.getGuestContext().get();
        if (guestContext == null) {
            return Response.seeOther(URI.create("/kcal/main-page")).build();
        }

        final var guestUid = guestContext.uid();
        final var recordCount = recordService.countByCreatedBy(guestUid);
        final var productCount = productService.countByCreatedBy(guestUid);

        if (recordCount == 0 && productCount == 0) {
            return Response.seeOther(URI.create("/kcal/main-page"))
                    .cookie(guestCookieService.createExpiredCookie())
                    .build();
        }

        final var data = new MergeGuestData();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();
        data.recordCount = recordCount;
        data.productCount = productCount;
        return Response.ok(Templates.mergeGuest(data)).build();
    }

    @POST
    public Response post(@Valid @NotNull @BeanParam final MergeGuestForm form) {
        final var guestContext = userIdentity.getGuestContext().get();
        if (guestContext == null) {
            return Response.seeOther(URI.create("/kcal/main-page")).build();
        }

        final var guestUid = guestContext.uid();
        final var userId = userIdentity.getUserId();

        if (form.isTransfer()) {
            log.info("User chose to transfer guest data from {} to {}", guestUid, userId);
            mergeGuestService.mergeGuestData(guestUid, userId);
        } else {
            log.info("User chose not to transfer guest data");
        }

        guestService.deleteByUid(guestUid);

        return Response.seeOther(URI.create("/kcal/main-page"))
                .cookie(guestCookieService.createExpiredCookie())
                .build();
    }
}
