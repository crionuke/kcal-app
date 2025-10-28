package app.starters.kcal.product;

import app.starters.kcal.service.TsQueryService;
import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.product.ProductSearch;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.Objects;

@ApplicationScoped
@AllArgsConstructor
public class ProductSearchRepository implements PanacheRepository<Product> {

    final TsQueryService tsQueryService;

    public PageResponse<Product> search(final String userId, final ProductSearch search) {
        final int pageSize = Objects.requireNonNullElse(search.size, 100);

        final var query = tsQueryService.buildTsQuery(search.phrase);

        final var countSql = """
                select count(*) from kcal_product
                where search_vector @@ to_tsquery('simple', :query)
                and deleted = false
                and (published = true or created_by = :userId)
                """;
        final var countQuery = getEntityManager().createNativeQuery(countSql, Long.class);
        countQuery.setParameter("query", query);
        countQuery.setParameter("userId", userId);
        final var totalItems = (Long) countQuery.getSingleResult();

        final var itemsSql = """
                select * from kcal_product
                where search_vector @@ to_tsquery('simple', :query)
                and deleted = false
                and (published = true or created_by = :userId)
                order by ts_rank(search_vector, to_tsquery('simple', :query)) desc, id asc
                """;
        final var itemsQuery = getEntityManager().createNativeQuery(itemsSql, Product.class);
        itemsQuery.setParameter("query", query);
        itemsQuery.setParameter("userId", userId);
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
