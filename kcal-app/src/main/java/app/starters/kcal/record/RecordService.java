package app.starters.kcal.record;

import app.starters.kcal.product.ProductService;
import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.record.NewInstantRecord;
import app.starters.schema.kcal.record.NewRecord;
import app.starters.schema.kcal.record.RecordFilter;
import app.starters.schema.kcal.record.UpdateRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class RecordService {

    final RecordFilterRepository recordFilterRepository;
    final RecordRepository recordRepository;
    final ProductService productService;

    public Record getUserRecordById(final Long id, final String userId) {
        return recordRepository.findByIdAndCreatedByRequired(id, userId);
    }

    public PageResponse<Record> filterUserRecords(final String userId, @Valid final RecordFilter filter) {
        final var authorizationFilter = new RecordAuthorizationFilter();
        authorizationFilter.createdBy = userId;
        return recordFilterRepository.filter(filter, authorizationFilter);
    }

    public Record createNewRecord(@Valid final NewRecord newRecord, final String userId) {
        final var product = productService.getUserProductById(newRecord.productId, userId);
        final var record = new Record();
        record.setCreatedBy(userId);
        record.setDayDate(newRecord.dayDate);
        record.setMealType(newRecord.mealType);
        record.setProduct(product);
        record.setQuantity(newRecord.quantity);
        recordRepository.persist(record);
        log.info("Created new record: {}", record);
        return record;
    }

    public Record createInstantRecord(@Valid final NewInstantRecord newInstantRecord, final String userId) {
        final var record = new Record();
        record.setCreatedBy(userId);
        record.setDayDate(newInstantRecord.dayDate);
        record.setMealType(newInstantRecord.mealType);
        record.setTitle(newInstantRecord.title);
        record.setEnergy(newInstantRecord.energy);
        recordRepository.persist(record);
        log.info("Created new instant record: {}", record);
        return record;
    }

    public Record updateById(final Record record, @Valid final UpdateRecord updateRecord) {
        if (record.getProduct() != null && updateRecord.quantity != null) {
            record.setQuantity(updateRecord.quantity);
        }
        if (record.getProduct() == null && updateRecord.energy != null) {
            record.setEnergy(updateRecord.energy);
        }
        recordRepository.persist(record);
        log.info("Updated record: {}", record);
        return record;
    }

    public void deleteById(final Record record) {
        record.setDeleted(true);
        recordRepository.persist(record);
        log.info("Deleted record: {}", record);
    }

    public long countByUser(final String userId) {
        return recordRepository.countByCreatedBy(userId);
    }

    public int transferOwnership(final String fromUserId, final String toUserId) {
        final var count = recordRepository.updateCreatedBy(fromUserId, toUserId);
        log.info("Transferred {} records from {} to {}", count, fromUserId, toUserId);
        return count;
    }
}
