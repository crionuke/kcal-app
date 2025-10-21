package app.starters.kcal.product;

import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.product.ProductFilter;
import app.starters.schema.kcal.product.ProductSortBy;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ProductFilterRepository implements PanacheRepository<Product> {

    public PageResponse<Product> filter(final ProductFilter filter) {
        return filter(filter, null);
    }

    public PageResponse<Product> filter(final ProductFilter filter,
                                        final ProductAuthorizationFilter authorizationFilter) {
        final var entityManager = Product.getEntityManager();
        final var criteriaBuilder = entityManager.getCriteriaBuilder();

        final var totalQuery = criteriaBuilder.createQuery(Long.class);
        final var totalRoot = totalQuery.from(Product.class);
        final var totalWhere = buildWherePredicate(criteriaBuilder, totalRoot, filter, authorizationFilter);
        totalQuery.select(criteriaBuilder.count(totalRoot)).where(totalWhere);
        final var totalItems = entityManager.createQuery(totalQuery).getSingleResult();

        final var itemsQuery = criteriaBuilder.createQuery(Product.class);
        final var itemsRoot = itemsQuery.from(Product.class);
        final var itemsWhere = buildWherePredicate(criteriaBuilder, itemsRoot, filter, authorizationFilter);
        final var itemsOrder = buildOrderExpressions(criteriaBuilder, itemsRoot, filter.sortBy);
        itemsQuery.select(itemsRoot).where(itemsWhere).orderBy(itemsOrder);
        final int pageNumber = Objects.requireNonNullElse(filter.page, 0);
        final int pageSize = Objects.requireNonNullElse(filter.size, 100);
        final var items = entityManager.createQuery(itemsQuery)
                .setFirstResult(pageNumber * pageSize)
                .setMaxResults(pageSize)
                .getResultList();

        final var response = new PageResponse<Product>();
        response.pageNumber = pageNumber;
        response.pageSize = pageSize;
        response.totalItems = totalItems;
        response.totalPages = (long) Math.ceil((double) totalItems / pageSize);
        response.itemsCount = items.size();
        response.items = items;

        return response;
    }

    Predicate buildWherePredicate(final CriteriaBuilder criteriaBuilder,
                                  final Root<Product> root,
                                  final ProductFilter filter,
                                  final ProductAuthorizationFilter authorizationFilter) {
        final var anyPredicates = new ArrayList<Predicate>();
        if (authorizationFilter != null) {
            anyPredicates.add(criteriaBuilder.equal(root.get("createdBy"), authorizationFilter.createdBy));
        }

        final var allPredicates = new ArrayList<Predicate>();
        if (filter.ids != null && !filter.ids.isEmpty()) {
            allPredicates.add(root.get("id").in(filter.ids));
        }
        if (filter.deleted != null) {
            allPredicates.add(criteriaBuilder.equal(root.get("deleted"), filter.deleted));
        }
        if (filter.createdBy != null && !filter.createdBy.isEmpty()) {
            allPredicates.add(root.get("createdBy").in(filter.createdBy));
        }

        final var authorizationPredicates = anyPredicates.isEmpty() ? criteriaBuilder.conjunction() :
                criteriaBuilder.or(anyPredicates.toArray(new Predicate[0]));
        final var filterPredicates = allPredicates.isEmpty() ? criteriaBuilder.conjunction() :
                criteriaBuilder.and(allPredicates.toArray(new Predicate[0]));

        return criteriaBuilder.and(authorizationPredicates, filterPredicates);
    }

    Order[] buildOrderExpressions(final CriteriaBuilder criteriaBuilder,
                                  final Root<Product> root,
                                  final List<ProductSortBy> sortBy) {
        final Order[] orderExpressions;
        if (sortBy != null && !sortBy.isEmpty()) {
            orderExpressions = sortBy.stream().map(value -> {
                        final var path = getSortPath(root, value);
                        return value.isAsc() ? criteriaBuilder.asc(path) : criteriaBuilder.desc(path);
                    })
                    .toArray(Order[]::new);
        } else {
            final var defaultPath = getSortPath(root, ProductSortBy.ID_ASC);
            orderExpressions = new Order[] {criteriaBuilder.asc(defaultPath)};
        }

        return orderExpressions;
    }

    Path<?> getSortPath(final Root<Product> root, final ProductSortBy sortBy) {
        return switch (sortBy) {
            case ID_ASC, ID_DESC -> root.get("id");
            case CREATED_AT_ASC, CREATED_AT_DESC -> root.get("createdAt");
            case CREATED_BY_ASC, CREATED_BY_DESC -> root.get("createdBy");
        };
    }
}
