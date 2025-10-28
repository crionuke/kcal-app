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

    public long countByCreatedBy(final String createdBy) {
        return count("createdBy", createdBy);
    }

    public int updateCreatedBy(final String oldCreatedBy, final String newCreatedBy) {
        return update("createdBy = ?1 where createdBy = ?2", newCreatedBy, oldCreatedBy);
    }
}
