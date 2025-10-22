package app.starters.kcal.page.editRecord;

import app.starters.kcal.record.Record;
import app.starters.kcal.record.RecordService;
import app.starters.schema.kcal.record.UpdateRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Transactional
@ApplicationScoped
@AllArgsConstructor
public class EditRecordService {

    final RecordService recordService;

    public Record update(final Long id,
                         final String userId,
                         final UpdateRecord updateRecord) {
        final var record = recordService.getByIdAndCreatedByRequired(id, userId);
        recordService.updateById(record, updateRecord);
        return record;
    }

    public Record delete(final Long id, final String userId) {
        final var record = recordService.getByIdAndCreatedByRequired(id, userId);
        recordService.deleteById(record);
        return record;
    }
}
