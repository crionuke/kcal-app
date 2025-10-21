package app.starters.kcal.record;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RecordRepository implements PanacheRepository<Record> {

    public Record findByIdRequired(final Long id) {
        return findByIdOptional(id)
                .orElseThrow(() -> new RecordNotFound(id));
    }
}
