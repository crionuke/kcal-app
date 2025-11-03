package app.starters.kcal.product;

import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.product.NewProduct;
import app.starters.schema.kcal.product.ProductFilter;
import app.starters.schema.kcal.product.ProductIcon;
import app.starters.schema.kcal.product.ProductSearch;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class ProductService {

    final ProductRepository productRepository;
    final ProductSearchRepository productSearchRepository;
    final ProductFilterRepository productFilterRepository;

    public Product getByIdAndCreatedByRequired(final Long id, final String createdBy) {
        return productRepository.findByIdRequired(id, createdBy);
    }

    public Product create(final String createdBy,
                          final NewProduct newProduct) {
        final var product = new Product();
        product.setCreatedBy(createdBy);
        product.setTitle(newProduct.title);
        product.setBrand(newProduct.brand);
        product.setEnergy(newProduct.energy);
        product.setBase(newProduct.base);
        product.setCarbs(newProduct.carbs);
        product.setProteins(newProduct.proteins);
        product.setFats(newProduct.fats);
        product.setIcon(newProduct.icon != null ? newProduct.icon : getRandomIcon());
        product.setPublished(false);

        productRepository.persist(product);
        log.info("Created new product: {}", product);
        return product;
    }

    ProductIcon getRandomIcon() {
        final var icons = ProductIcon.values();
        final var randomIndex = ThreadLocalRandom.current().nextInt(icons.length);
        return icons[randomIndex];
    }

    public PageResponse<Product> search(final String userId, final ProductSearch search) {
        return productSearchRepository.search(userId, search);
    }

    public PageResponse<Product> filter(final String createdBy, final ProductFilter filter) {
        final var authorizationFilter = new ProductAuthorizationFilter();
        authorizationFilter.createdBy = createdBy;
        return productFilterRepository.filter(filter, authorizationFilter);
    }

    public long countByCreatedBy(final String createdBy) {
        return productRepository.countByCreatedBy(createdBy);
    }

    public int transferOwnership(final String fromUserId, final String toUserId) {
        final var count = productRepository.updateCreatedBy(fromUserId, toUserId);
        log.info("Transferred {} products from {} to {}", count, fromUserId, toUserId);
        return count;
    }
}
