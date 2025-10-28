package app.starters.kcal.record;

import app.starters.kcal.product.Product;
import app.starters.kcal.product.ProductRepository;
import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.record.NewRecord;
import app.starters.schema.kcal.record.RecordFilter;
import app.starters.schema.kcal.record.UpdateRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;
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

    public Record getByIdAndCreatedByRequired(final Long id, final String createdBy) {
        return recordRepository.findByIdAndCreatedByRequired(id, createdBy);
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

    public Record updateById(final Record record, final UpdateRecord updateRecord) {
        record.setQuantity(updateRecord.quantity);
        recordRepository.persist(record);
        log.info("Updated record: {}", record);
        return record;
    }

    public void deleteById(final Record record) {
        record.setDeleted(true);
        recordRepository.persist(record);
        log.info("Deleted record: {}", record);
    }

    public long countByCreatedBy(final String createdBy) {
        return recordRepository.countByCreatedBy(createdBy);
    }

    public int transferOwnership(final String fromUserId, final String toUserId) {
        final var count = recordRepository.updateCreatedBy(fromUserId, toUserId);
        log.info("Transferred {} records from {} to {}", count, fromUserId, toUserId);
        return count;
    }
}
