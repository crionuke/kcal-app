package app.starters.kcal.page.mergeGuest;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("mergeGuest")
public interface MergeGuestMessages {

    @Message
    String title();

    @Message
    String question();

    @Message
    String yes();

    @Message
    String no();
}
