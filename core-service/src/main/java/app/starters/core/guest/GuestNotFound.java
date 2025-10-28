package app.starters.core.guest;

import app.starters.core.error.NotFound;

public class GuestNotFound extends NotFound {

    public GuestNotFound(final String uid) {
        super("Guest not found for uid: " + uid);
    }
}
