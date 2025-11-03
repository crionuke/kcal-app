package app.starters.kcal.product;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class ProductRepository implements PanacheRepository<Product> {

    public Optional<Product> findByIdOptional(final Long id, final String createdBy) {
        return find("id = ?1 and createdBy = ?2", id, createdBy)
                .singleResultOptional();
    }

    public Product findByIdRequired(final Long id, final String createdBy) {
        return findByIdOptional(id, createdBy)
                .orElseThrow(() -> new ProductNotFound(id));
    }

    public Optional<Product> findByIdNotDeleted(final Long id, final String createdBy) {
        return find("id = ?1 and createdBy = ?2 and deleted = false", id, createdBy)
                .singleResultOptional();
    }

    public Product findByIdNotDeletedRequired(final Long id, final String createdBy) {
        return findByIdNotDeleted(id, createdBy)
                .orElseThrow(() -> new ProductNotFound(id));
    }

    public long countByCreatedBy(final String createdBy) {
        return count("createdBy = ?1 and deleted = false", createdBy);
    }

    public int updateCreatedBy(final String oldCreatedBy, final String newCreatedBy) {
        return update("createdBy = ?1 where createdBy = ?2", newCreatedBy, oldCreatedBy);
    }
}
