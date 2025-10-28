package app.starters.core.error;

public class ForbiddenRequest extends RuntimeException {

    public ForbiddenRequest(final String method,
                            final String path) {
        super("Forbidden %s %s".formatted(method, path));
    }
}
