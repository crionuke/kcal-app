package app.starters.kcal.page.newRecord;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.page.FormType;
import app.starters.kcal.product.ProductService;
import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.CacheService;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;
import app.starters.schema.kcal.record.NewInstantRecord;
import app.starters.schema.kcal.record.NewRecord;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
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

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/new-record")
public class NewRecordPage {

    final NewRecordService newRecordService;
    final ProductService productService;
    final RecordService recordService;
    final CacheService cacheService;

    final UserIdentity userIdentity;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance newRecord(NewRecordData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response get(@NotNull @QueryParam("date") final LocalDate date,
                        @NotNull @QueryParam("meal") final MealType meal,
                        @QueryParam("copyFrom") final Long copyFrom,
                        @QueryParam("productId") final Long productId,
                        @CookieParam(NewRecordCookie.ERROR_COOKIE) final Cookie errors) {
        if ((copyFrom == null && productId == null) || (copyFrom != null && productId != null)) {
            throw new BadRequestException("Exactly one of 'copyFrom' or 'productId' must be provided");
        }

        final var thisDay = date.atStartOfDay(userIdentity.getZone()).toOffsetDateTime();

        final var data = new NewRecordData();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();

        data.date = thisDay.toLocalDate();
        data.meal = meal;

        if (copyFrom != null) {
            final var record = recordService.getUserRecordById(copyFrom, userIdentity.getUserId());

            if (record.getProduct() == null) {
                final var newInstantRecord = new NewInstantRecord();
                newInstantRecord.dayDate = thisDay.toLocalDate();
                newInstantRecord.mealType = meal;
                newInstantRecord.energy = record.getEnergy();
                newInstantRecord.title = record.getTitle();

                recordService.createInstantRecord(newInstantRecord, userIdentity.getUserId());

                final var mainPageUri = UriBuilder.fromPath("/kcal/main-page")
                        .queryParam("date", thisDay.toLocalDate())
                        .build();
                return Response.seeOther(mainPageUri).build();
            } else {
                data.product = record.getProduct().getTitle();
                data.productId = record.getProduct().getId();
                data.energy = record.getProduct().getEnergy();
                data.base = record.getProduct().getBase();
                data.quantity = record.getQuantity().toPlainString();
            }

        } else {
            final var product = productService.getUserProductById(productId, userIdentity.getUserId());
            data.product = product.getTitle();
            data.productId = product.getId();
            data.energy = product.getEnergy();
            data.base = product.getBase();
            data.quantity = product.getBase().equals(EnergyBase.TOTAL) ? "1" : "100";
        }

        final var cachedForm = cacheService.getFormDraft(userIdentity.getUserId(), FormType.NEW_RECORD,
                NewRecordForm.class);
        cachedForm.ifPresent(form -> {
            data.quantity = form.getQuantity();
        });

        final var responseBuilder = Response.ok(Templates.newRecord(data));
        if (errors != null) {
            data.errors = newRecordService.decodeErrorCookie(errors);
            responseBuilder.cookie(newRecordService.clearErrorCookie());
        }

        return responseBuilder.build();
    }

    @POST
    public Object post(@Valid @BeanParam final NewRecordForm form) {
        final var userId = userIdentity.getUserId();
        cacheService.putFormDraft(userId, FormType.NEW_RECORD, form, Duration.ofHours(1));

        final var errors = new ArrayList<NewRecordError>();
        final var quantity = newRecordService.parseQuantityValue(form, errors);

        if (!errors.isEmpty()) {
            final var redirectUri = UriBuilder.fromPath("/kcal/add-product/new-record")
                    .queryParam("date", form.getDate())
                    .queryParam("meal", form.getMeal())
                    .queryParam("productId", form.getProductId())
                    .build();
            final var cookie = newRecordService.encodeErrorCookie(errors);
            return Response.seeOther(redirectUri)
                    .cookie(cookie)
                    .build();
        }

        final var newRecord = new NewRecord();
        newRecord.dayDate = form.getDate();
        newRecord.mealType = form.getMeal();
        newRecord.productId = form.getProductId();
        newRecord.quantity = quantity;

        recordService.createNewRecord(newRecord, userId);

        cacheService.deleteFormDraft(userId, FormType.NEW_RECORD);

        final var mainPageUri = UriBuilder.fromPath("/kcal/main-page")
                .queryParam("date", form.getDate())
                .build();
        return Response.seeOther(mainPageUri).build();
    }
}
