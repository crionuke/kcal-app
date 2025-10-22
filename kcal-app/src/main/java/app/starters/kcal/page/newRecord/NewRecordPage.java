package app.starters.kcal.page.newRecord;

import app.starters.kcal.product.ProductService;
import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.schema.kcal.record.MealType;
import app.starters.schema.kcal.record.NewRecord;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/new-record")
public class NewRecordPage {

    final UserIdentity userIdentity;
    final RecordService recordService;
    final ProductService productService;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance newRecord(NewRecordData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@NotNull @QueryParam("date") final LocalDate date,
                                @NotNull @QueryParam("meal") final MealType meal,
                                @QueryParam("copyFrom") final Long copyFrom,
                                @QueryParam("productId") final Long productId) {
        if ((copyFrom == null && productId == null) || (copyFrom != null && productId != null)) {
            throw new BadRequestException("Exactly one of 'copyFrom' or 'productId' must be provided");
        }

        final var thisDay = date.atStartOfDay(userIdentity.getZone()).toOffsetDateTime();

        final var data = new NewRecordData();
        data.date = thisDay.toLocalDate();
        data.meal = meal;
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();

        if (copyFrom != null) {
            final var record = recordService.getById(copyFrom);
            data.product = record.getProduct().getTitle();
            data.productId = record.getProduct().getId();
            data.quantity = record.getQuantity();
        } else {
            final var product = productService.getById(productId);
            data.product = product.getTitle();
            data.productId = product.getId();
            data.quantity = calculateQuantity(product);
        }

        return Templates.newRecord(data);
    }

    @POST
    public Response post(@Valid @BeanParam final NewRecordForm form) {
        final var newRecord = new NewRecord();
        newRecord.quantity = form.getQuantity();
        newRecord.dayDate = form.getDate();
        newRecord.mealType = form.getMeal();

        recordService.create(userIdentity.getUserId(), form.getProductId(), newRecord);
        return Response.seeOther(URI.create("/kcal/main-page?date=" + form.getDate())).build();
    }

    private BigDecimal calculateQuantity(final app.starters.kcal.product.Product product) {
        if (product.getServings() != null && product.getServings() > 0) {
            return BigDecimal.ONE;
        }

        if (product.getWeight() != null && product.getWeight().compareTo(BigDecimal.ZERO) > 0) {
            return product.getWeight();
        }

        if (product.getVolume() != null && product.getVolume().compareTo(BigDecimal.ZERO) > 0) {
            return product.getVolume();
        }

        return new BigDecimal("1");
    }
}
