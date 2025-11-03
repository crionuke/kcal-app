package app.starters.kcal.page.instantRecord;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.page.FormType;
import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.CacheService;
import app.starters.schema.kcal.record.MealType;
import app.starters.schema.kcal.record.NewInstantRecord;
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
import java.time.LocalDate;
import java.util.ArrayList;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/instant-record")
public class InstantRecordPage {

    final InstantRecordService instantRecordService;
    final RecordService recordService;
    final CacheService cacheService;
    final UserIdentity userIdentity;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance instantRecord(InstantRecordData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response get(@NotNull @QueryParam("date") final LocalDate date,
                        @NotNull @QueryParam("meal") final MealType meal,
                        @CookieParam(InstantRecordCookie.ERROR_COOKIE) final Cookie errors) {
        final var thisDay = date.atStartOfDay(userIdentity.getZone()).toOffsetDateTime();

        final var data = new InstantRecordData();
        data.date = thisDay.toLocalDate();
        data.meal = meal;
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();

        final var cachedForm = cacheService.getFormDraft(userIdentity.getUserId(), FormType.NEW_INSTANT_RECORD,
                InstantRecordForm.class);
        cachedForm.ifPresent(form -> {
            data.title = form.getTitle();
            data.energy = form.getEnergy();
        });

        final var responseBuilder = Response.ok(Templates.instantRecord(data));
        if (errors != null) {
            data.errors = instantRecordService.decodeErrorCookie(errors);
            responseBuilder.cookie(instantRecordService.clearErrorCookie());
        }

        return responseBuilder.build();
    }

    @POST
    public Object post(@Valid @BeanParam final InstantRecordForm form) {
        final var userId = userIdentity.getUserId();
        cacheService.putFormDraft(userId, FormType.NEW_INSTANT_RECORD, form, Duration.ofHours(1));

        final var errors = new ArrayList<InstantRecordError>();

        if (form.getTitle() == null || form.getTitle().trim().isEmpty()) {
            errors.add(InstantRecordError.TITLE_REQUIRED);
        }

        final var energy = instantRecordService.parseEnergyValue(form, errors);

        if (!errors.isEmpty()) {
            final var redirectUri = UriBuilder.fromPath("/kcal/add-product/instant-record")
                    .queryParam("date", form.getDate())
                    .queryParam("meal", form.getMeal())
                    .build();
            final var cookie = instantRecordService.encodeErrorCookie(errors);
            return Response.seeOther(redirectUri)
                    .cookie(cookie)
                    .build();
        }

        final var newInstantRecord = new NewInstantRecord();
        newInstantRecord.title = form.getTitle().trim();
        newInstantRecord.energy = energy;
        newInstantRecord.dayDate = form.getDate();
        newInstantRecord.mealType = form.getMeal();

        recordService.createInstantRecord(newInstantRecord, userId);

        cacheService.deleteFormDraft(userId, FormType.NEW_INSTANT_RECORD);

        final var redirectUrl = "/kcal/main-page?date=%s".formatted(form.getDate());
        return Response.seeOther(URI.create(redirectUrl)).build();
    }
}
