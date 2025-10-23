package app.starters.kcal.product;

import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.product.ProductSearch;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ProductSearchRepository implements PanacheRepository<Product> {

    public PageResponse<Product> search(final ProductSearch search) {
        final int pageSize = Objects.requireNonNullElse(search.size, 100);

        final var countSql = """
                select count(*) from kcal_product
                where search_vector @@ plainto_tsquery('simple', :phrase)
                and deleted = false
                """;
        final var countQuery = getEntityManager().createNativeQuery(countSql, Long.class);
        countQuery.setParameter("phrase", search.phrase);
        final var totalItems = (Long) countQuery.getSingleResult();

        final var itemsSql = """
                select * from kcal_product
                where search_vector @@ plainto_tsquery('simple', :phrase)
                and deleted = false
                order by ts_rank(search_vector, plainto_tsquery('simple', :phrase)) desc, id asc
                """;
        final var itemsQuery = getEntityManager().createNativeQuery(itemsSql, Product.class);
        itemsQuery.setParameter("phrase", search.phrase);
        itemsQuery.setMaxResults(pageSize);
        @SuppressWarnings("unchecked")
        final var items = (List<Product>) itemsQuery.getResultList();

        final var response = new PageResponse<Product>();
        response.pageNumber = 0;
        response.pageSize = pageSize;
        response.totalItems = totalItems;
        response.totalPages = (long) Math.ceil((double) totalItems / pageSize);
        response.itemsCount = items.size();
        response.items = items;

        return response;
    }
}
