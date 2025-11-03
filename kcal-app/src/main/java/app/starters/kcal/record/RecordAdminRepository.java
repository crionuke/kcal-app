package app.starters.kcal.record;

import app.starters.schema.common.PageResponse;
import app.starters.schema.kcal.record.RecordFilter;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class RecordAdminRepository implements PanacheRepository<Record> {

    final RecordFilterRepository recordFilterRepository;

    public PageResponse<Record> filter(final RecordFilter filter) {
        return recordFilterRepository.filter(filter, null);
    }
}
