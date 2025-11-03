package app.starters.kcal.product;

import app.starters.kcal.service.IconService;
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

    final ProductFilterRepository productFilterRepository;
    final ProductSearchRepository productSearchRepository;
    final ProductRepository productRepository;
    final IconService iconService;

    public Product getUserProductById(final Long id, final String userId) {
        return productRepository.findByIdNotDeletedRequired(id, userId);
    }

    public Product createNewProduct(final NewProduct newProduct, final String userId) {
        final var product = new Product();
        product.setCreatedBy(userId);
        product.setTitle(newProduct.title);
        product.setBrand(newProduct.brand);
        product.setEnergy(newProduct.energy);
        product.setBase(newProduct.base);
        product.setCarbs(newProduct.carbs);
        product.setProteins(newProduct.proteins);
        product.setFats(newProduct.fats);
        product.setIcon(newProduct.icon != null ? newProduct.icon : iconService.getRandomIcon());
        product.setPublished(false);

        productRepository.persist(product);
        log.info("Created new product: {}", product);
        return product;
    }

    public PageResponse<Product> searchUserProducts(final ProductSearch search, final String userId) {
        return productSearchRepository.search(userId, search);
    }

    public PageResponse<Product> filterUserProducts(final ProductFilter filter, final String userId) {
        final var authorizationFilter = new ProductAuthorizationFilter();
        authorizationFilter.createdBy = userId;
        return productFilterRepository.filter(filter, authorizationFilter);
    }

    public long countByUser(final String userId) {
        return productRepository.countByCreatedBy(userId);
    }

    public int transferOwnership(final String fromUserId, final String toUserId) {
        final var count = productRepository.updateCreatedBy(fromUserId, toUserId);
        log.info("Transferred {} products from {} to {}", count, fromUserId, toUserId);
        return count;
    }
}
