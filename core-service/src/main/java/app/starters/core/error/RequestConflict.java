package app.starters.core.error;

public class RequestConflict extends RuntimeException {
    public RequestConflict() {
        super();
    }

    public RequestConflict(String message) {
        super(message);
    }

    public RequestConflict(String message, Throwable cause) {
        super(message, cause);
    }

    public RequestConflict(Throwable cause) {
        super(cause);
    }

    protected RequestConflict(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}