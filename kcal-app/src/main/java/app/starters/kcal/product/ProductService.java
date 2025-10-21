package app.starters.kcal.product;

import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class ProductService {

    final ProductRepository productRepository;

    public Product getById(final Long id) {
        return productRepository.findByIdRequired(id);
    }

    public Product create(final String createdBy,
                          final String title,
                          final String brand,
                          final BigDecimal energy,
                          final BigDecimal weight,
                          final WeightUnit weightUnit,
                          final Integer servings,
                          final ServingUnit servingUnit,
                          final BigDecimal volume,
                          final VolumeUnit volumeUnit,
                          final BigDecimal carbs,
                          final BigDecimal proteins,
                          final BigDecimal fats) {
        final var product = new Product();
        product.setCreatedBy(createdBy);
        product.setTitle(title);
        product.setBrand(brand);
        product.setEnergy(energy);
        product.setWeight(weight);
        product.setWeightUnit(weightUnit);
        product.setServings(servings);
        product.setServingUnit(servingUnit);
        product.setVolume(volume);
        product.setVolumeUnit(volumeUnit);
        product.setCarbs(carbs);
        product.setProteins(proteins);
        product.setFats(fats);

        productRepository.persist(product);
        log.info("Created new product: {}", title);
        return product;
    }
}
