package app.starters.kcal.goal;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.Optional;

@ApplicationScoped
public class GoalRepository implements PanacheRepository<Goal> {

    public Optional<Goal> findByIdOptional(final Long id, final String createdBy) {
        return find("id = ?1 and createdBy = ?2", id, createdBy)
                .singleResultOptional();
    }

    public Optional<Goal> findByCreatedByAndDayDate(final String createdBy, final LocalDate dayDate) {
        return find("createdBy = ?1 and dayDate = ?2 and deleted = false", createdBy, dayDate)
                .singleResultOptional();
    }

    public Optional<Goal> findLatestForDay(final String createdBy, final LocalDate dayDate) {
        return find("createdBy = ?1 and dayDate <= ?2 and deleted = false order by dayDate desc", createdBy, dayDate)
                .firstResultOptional();
    }
}
