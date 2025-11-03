package app.starters.kcal.page.searchProducts;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.product.ProductService;
import app.starters.kcal.security.UserIdentity;
import app.starters.schema.kcal.product.ProductFilter;
import app.starters.schema.kcal.product.ProductSearch;
import app.starters.schema.kcal.product.ProductSortBy;
import app.starters.schema.kcal.record.MealType;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/search-products")
public class SearchProductsPage {

    final ProductService productService;
    final UserIdentity userIdentity;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance searchProducts(final SearchProductsData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@NotNull @QueryParam("date") final LocalDate date,
                                @NotNull @QueryParam("meal") final MealType meal,
                                @QueryParam("phrase") final String phrase) {
        final var data = new SearchProductsData();

        data.date = date;
        data.meal = meal;
        data.phrase = phrase;
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();

        if (phrase != null && !phrase.isBlank()) {
            final var search = new ProductSearch();
            search.phrase = phrase.trim();
            search.size = 50;

            final var results = productService.searchUserProducts(search, userIdentity.getUserId());

            data.products = results.items.stream()
                    .map(product -> {
                        final var productData = new SearchProductsData.ProductData();
                        productData.id = product.getId();
                        productData.title = product.getTitle();
                        productData.brand = product.getBrand();
                        productData.energy = product.getEnergy();
                        productData.base = product.getBase();
                        return productData;
                    })
                    .toList();
        } else {
            final var filter = new ProductFilter();
            filter.sortBy = List.of(ProductSortBy.CREATED_AT_DESC);
            filter.size = 50;

            final var results = productService.filterUserProducts(filter, userIdentity.getUserId());

            data.products = results.items.stream()
                    .map(product -> {
                        final var productData = new SearchProductsData.ProductData();
                        productData.id = product.getId();
                        productData.title = product.getTitle();
                        productData.brand = product.getBrand();
                        productData.energy = product.getEnergy();
                        productData.base = product.getBase();
                        return productData;
                    })
                    .toList();
        }

        return Templates.searchProducts(data);
    }
}
