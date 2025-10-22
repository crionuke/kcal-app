package app.starters.kcal.goal;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class GoalService {

    final GoalRepository goalRepository;

    public Goal updateOrCreate(final String createdBy, final LocalDate dayDate, final BigDecimal goalValue) {
        final var existingGoal = goalRepository.findByCreatedByAndDayDate(createdBy, dayDate);
        if (existingGoal.isPresent()) {
            final var goal = existingGoal.get();
            goal.setGoalValue(goalValue);
            log.info("Updated goal: {}", goal);
            return goal;
        } else {
            final var goal = new Goal();
            goal.setCreatedBy(createdBy);
            goal.setDayDate(dayDate);
            goal.setGoalValue(goalValue);
            goalRepository.persist(goal);
            log.info("Created new goal: {}", goal);
            return goal;
        }
    }

    public Optional<Goal> getForDay(final String createdBy, final LocalDate dayDate) {
        return goalRepository.findLatestForDay(createdBy, dayDate);
    }
}
