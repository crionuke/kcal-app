package app.starters.kcal.goal;

import java.time.LocalDate;

public class GoalNotFound extends RuntimeException {

    public GoalNotFound(final Long id) {
        super("Goal not found for id: " + id);
    }

    public GoalNotFound(final LocalDate date) {
        super("Goal not found for date: " + date);
    }
}
