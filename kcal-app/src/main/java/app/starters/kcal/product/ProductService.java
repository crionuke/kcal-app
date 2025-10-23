package app.starters.kcal.product;

import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.product.NewProduct;
import app.starters.schema.kcal.product.ProductSearch;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class ProductService {

    final ProductRepository productRepository;
    final ProductSearchRepository productSearchRepository;

    public Product getById(final Long id) {
        return productRepository.findByIdRequired(id);
    }

    public Product create(final String createdBy,
                          final NewProduct newProduct) {
        final var product = new Product();
        product.setCreatedBy(createdBy);
        product.setTitle(newProduct.title);
        product.setBrand(newProduct.brand);
        product.setEnergy(newProduct.energy);
        product.setWeight(newProduct.weight);
        product.setWeightUnit(newProduct.weightUnit);
        product.setServings(newProduct.servings);
        product.setServingUnit(newProduct.servingUnit);
        product.setVolume(newProduct.volume);
        product.setVolumeUnit(newProduct.volumeUnit);
        product.setCarbs(newProduct.carbs);
        product.setProteins(newProduct.proteins);
        product.setFats(newProduct.fats);

        productRepository.persist(product);
        log.info("Created new product: {}", product);
        return product;
    }

    public PageResponse<Product> search(final ProductSearch search) {
        return productSearchRepository.search(search);
    }
}
