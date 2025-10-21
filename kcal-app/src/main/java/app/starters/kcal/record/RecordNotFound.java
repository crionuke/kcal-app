package app.starters.kcal.record;

public class RecordNotFound extends RuntimeException {

    public RecordNotFound(final Long id) {
        super("Record not found for id: " + id);
    }
}
