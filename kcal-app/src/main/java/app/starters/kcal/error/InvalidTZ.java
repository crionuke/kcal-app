package app.starters.kcal.error;

public class InvalidTZ extends RuntimeException {

    public InvalidTZ(final String tz) {
        super("Invalid time zone: %s".formatted(tz));
    }
}
