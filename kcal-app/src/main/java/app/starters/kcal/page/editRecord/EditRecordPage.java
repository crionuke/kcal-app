package app.starters.kcal.page.editRecord;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.extenstion.BigDecimalExtensions;
import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.CacheService;
import app.starters.kcal.page.FormType;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.UpdateRecord;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/edit-record")
public class EditRecordPage {

    final EditRecordService editRecordService;
    final RecordService recordService;
    final UserIdentity userIdentity;
    final CacheService cacheService;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance editRecord(EditRecordData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response get(@NotNull @QueryParam("id") final Long id,
                        @CookieParam(EditRecordCookie.ERROR_COOKIE) final Cookie errors) {
        final var record = recordService.getByIdAndCreatedByRequired(id, userIdentity.getUserId());

        final var data = new EditRecordData();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();

        data.date = record.getDayDate();
        data.recordId = record.getId();
        data.meal = record.getMealType();
        data.isInstant = record.getProduct() == null;

        if (data.isInstant) {
            data.title = record.getTitle();
            data.energy = BigDecimalExtensions.display(record.getEnergy());
            data.base = EnergyBase.TOTAL;
        } else {
            data.title = record.getProduct().getTitle();
            data.energy = BigDecimalExtensions.display(record.getProduct().getEnergy());
            data.base = record.getProduct().getBase();
            data.quantity = BigDecimalExtensions.display(record.getQuantity());
        }

        final var cachedForm = cacheService.getFormDraft(userIdentity.getUserId(), FormType.EDIT_RECORD,
                String.valueOf(id), EditRecordForm.class);
        cachedForm.ifPresent(form -> {
            if (data.isInstant) {
                data.energy = form.getEnergy();
            } else {
                data.quantity = form.getQuantity();
            }
        });

        final var responseBuilder = Response.ok(Templates.editRecord(data));
        if (errors != null) {
            data.errors = editRecordService.decodeErrorCookie(errors);
            responseBuilder.cookie(editRecordService.clearErrorCookie());
        }

        return responseBuilder.build();
    }

    @POST
    @Path("/{id}/update")
    public Object update(@NotNull @PathParam("id") final Long id,
                         @Valid @BeanParam final EditRecordForm form) {
        final var userId = userIdentity.getUserId();
        cacheService.putFormDraft(userId, FormType.EDIT_RECORD, String.valueOf(id), form, Duration.ofHours(1));

        final var record = recordService.getByIdAndCreatedByRequired(id, userId);
        final var errors = new ArrayList<EditRecordError>();
        final var updateRecord = new UpdateRecord();

        if (record.getProduct() != null) {
            updateRecord.quantity = editRecordService.parseQuantityValue(form, errors);
        } else {
            updateRecord.energy = editRecordService.parseEnergyValue(form, errors);
        }

        if (errors.isEmpty()) {
            editRecordService.update(id, userId, updateRecord);
            cacheService.deleteFormDraft(userId, FormType.EDIT_RECORD, String.valueOf(id));
            final var mainPageUri = UriBuilder.fromPath("/kcal/main-page")
                    .queryParam("date", record.getDayDate())
                    .build();
            return Response.seeOther(mainPageUri).build();
        } else {
            final var redirectUri = UriBuilder.fromPath("/kcal/edit-record")
                    .queryParam("id", id)
                    .build();
            final var cookie = editRecordService.encodeErrorCookie(errors);
            return Response.seeOther(redirectUri)
                    .cookie(cookie)
                    .build();
        }
    }

    @POST
    @Path("/{id}/delete")
    public Response delete(@NotNull @PathParam("id") final Long id) {
        final var userId = userIdentity.getUserId();
        final var record = editRecordService.delete(id, userId);
        return Response.seeOther(URI.create("/kcal/main-page?date=" + record.getDayDate())).build();
    }
}
