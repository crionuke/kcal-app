package app.starters.kcal.page.newProduct;

import app.starters.kcal.product.Product;
import app.starters.kcal.product.ProductService;
import app.starters.kcal.record.Record;
import app.starters.kcal.record.RecordService;
import app.starters.schema.kcal.product.NewProduct;
import app.starters.schema.kcal.record.NewRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class NewProductService {

    final ProductService productService;
    final RecordService recordService;

    public Record recordNewProduct(final String createdBy, final NewProductForm form) {
        final var newProduct = new NewProduct();
        newProduct.title = form.getTitle();
        newProduct.energy = form.getEnergy();
        newProduct.brand = form.getBrand();
        newProduct.weight = form.getWeight();
        newProduct.weightUnit = form.getWeightUnit();
        newProduct.servings = form.getServings();
        newProduct.servingUnit = form.getServingUnit();
        newProduct.volume = form.getVolume();
        newProduct.volumeUnit = form.getVolumeUnit();
        newProduct.carbs = form.getCarbs();
        newProduct.proteins = form.getProteins();
        newProduct.fats = form.getFats();

        final var product = productService.create(createdBy, newProduct);

        final var quantity = calculateQuantity(product);

        final var newRecord = new NewRecord();
        newRecord.quantity = quantity;
        newRecord.dayDate = form.getDate();
        newRecord.mealType = form.getMealType();

        final var record = recordService.create(createdBy, product, newRecord);

        log.info("Created product {} and record {} for user {}", product.getId(), record.getId(), createdBy);
        return record;
    }

    private BigDecimal calculateQuantity(final Product product) {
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
