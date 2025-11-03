package app.starters.kcal.guest;

public class GuestNotFound extends RuntimeException {

    public GuestNotFound(final String uid) {
        super("Guest not found for uid: " + uid);
    }
}
