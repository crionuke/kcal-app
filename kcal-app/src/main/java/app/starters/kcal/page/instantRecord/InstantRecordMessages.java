package app.starters.kcal.page.instantRecord;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("instantRecord")
public interface InstantRecordMessages {

    @Message
    String title();

    @Message
    String titlePlaceholder();

    @Message
    String energyPlaceholder();
}
