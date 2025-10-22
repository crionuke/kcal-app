package app.starters.kcal.record;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RecordRepository implements PanacheRepository<Record> {

    public Record findByIdRequired(final Long id) {
        return findByIdOptional(id)
                .orElseThrow(() -> new RecordNotFound(id));
    }

    public Record findByIdAndCreatedByRequired(final Long id, final String createdBy) {
        return find("id = ?1 and createdBy = ?2", id, createdBy)
                .singleResultOptional()
                .orElseThrow(() -> new RecordNotFound(id));
    }
}
