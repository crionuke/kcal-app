package app.starters.kcal.goal;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.Optional;

@ApplicationScoped
public class GoalRepository implements PanacheRepository<Goal> {

    public Optional<Goal> findByIdOptional(final Long id) {
        return find("id", id)
                .singleResultOptional();
    }

    public Optional<Goal> findByIdNotDeleted(final Long id) {
        return find("id = ?1 and deleted = false", id)
                .singleResultOptional();
    }

    public Goal findByIdRequired(final Long id) {
        return findByIdOptional(id)
                .orElseThrow(() -> new GoalNotFound(id));
    }

    public Goal findByIdNotDeletedRequired(final Long id) {
        return findByIdNotDeleted(id)
                .orElseThrow(() -> new GoalNotFound(id));
    }

    public Optional<Goal> findByCreatedByAndDayDate(final String createdBy, final LocalDate dayDate) {
        return find("createdBy = ?1 and dayDate = ?2 and deleted = false", createdBy, dayDate)
                .singleResultOptional();
    }

    public Optional<Goal> findLatestForDay(final String createdBy, final LocalDate dayDate) {
        return find("createdBy = ?1 and dayDate <= ?2 and deleted = false order by createdAt desc", createdBy, dayDate)
                .firstResultOptional();
    }
}
