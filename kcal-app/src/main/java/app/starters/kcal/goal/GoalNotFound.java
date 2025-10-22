package app.starters.kcal.goal;

public class GoalNotFound extends RuntimeException {

    public GoalNotFound(final Long id) {
        super("Goal not found for id: " + id);
    }
}
