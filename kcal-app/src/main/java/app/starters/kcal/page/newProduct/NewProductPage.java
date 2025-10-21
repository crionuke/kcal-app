package app.starters.kcal.page.newProduct;

import app.starters.kcal.security.UserIdentity;
import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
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
import java.time.OffsetDateTime;
import java.util.Arrays;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/new-product")
public class NewProductPage {

    final UserIdentity userIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance newProduct(NewProductData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        final var thisDay = OffsetDateTime.now(userIdentity.getZone());

        final var data = new NewProductData();
        data.date = thisDay.toLocalDate();
        data.weightUnits = Arrays.stream(WeightUnit.values()).toList();
        data.selectedWeightUnit = WeightUnit.GRAMS;
        data.servingUnits = Arrays.stream(ServingUnit.values()).toList();
        data.selectedServingUnit = ServingUnit.ITEMS;
        data.volumeUnits = Arrays.stream(VolumeUnit.values()).toList();
        data.selectedVolumeUnit = VolumeUnit.MILLILITRES;
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getName();
        return Templates.newProduct(data);
    }

    @POST
    public Response post(@Valid @BeanParam final NewProductForm form) {
        log.info("Received form data: {}", form);
        return Response.seeOther(URI.create("/kcal/main-page")).build();
    }
}
