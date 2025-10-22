package app.starters.kcal.record;

import app.starters.kcal.product.Product;
import app.starters.kcal.product.ProductRepository;
import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.record.NewRecord;
import app.starters.schema.kcal.record.RecordFilter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class RecordService {

    final RecordRepository recordRepository;
    final RecordFilterRepository recordFilterRepository;
    final ProductRepository productRepository;

    public Record getById(final Long id) {
        return recordRepository.findByIdRequired(id);
    }

    public PageResponse<Record> filter(final String createdBy, final RecordFilter filter) {
        final var authorizationFilter = new RecordAuthorizationFilter();
        authorizationFilter.createdBy = createdBy;
        return recordFilterRepository.filter(filter, authorizationFilter);
    }

    public Record create(final String createdBy,
                         final Long productId,
                         final NewRecord newRecord) {
        final var product = productRepository.findByIdNotDeletedRequired(productId);

        final var record = new Record();
        record.setCreatedBy(createdBy);
        record.setProduct(product);
        record.setQuantity(newRecord.quantity);
        record.setDayDate(newRecord.dayDate);
        record.setMealType(newRecord.mealType);

        recordRepository.persist(record);
        log.info("Created new record: {}", record);
        return record;
    }

    public Record create(final String createdBy,
                         final Product product,
                         final NewRecord newRecord) {
        final var record = new Record();
        record.setCreatedBy(createdBy);
        record.setProduct(product);
        record.setQuantity(newRecord.quantity);
        record.setDayDate(newRecord.dayDate);
        record.setMealType(newRecord.mealType);

        recordRepository.persist(record);
        log.info("Created new record: {}", record);
        return record;
    }
}
