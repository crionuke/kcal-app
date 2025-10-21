package app.starters.kcal.product;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class ProductRepository implements PanacheRepository<Product> {

    public Optional<Product> findByIdOptional(final Long id) {
        return find("id", id)
                .singleResultOptional();
    }

    public Optional<Product> findByIdNotDeleted(final Long id) {
        return find("id = ?1 and deleted = false", id)
                .singleResultOptional();
    }

    public Product findByIdRequired(final Long id) {
        return findByIdOptional(id)
                .orElseThrow(() -> new ProductNotFound(id));
    }

    public Product findByIdNotDeletedRequired(final Long id) {
        return findByIdNotDeleted(id)
                .orElseThrow(() -> new ProductNotFound(id));
    }
}
