package app.starters.kcal.page.recentRecords;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("recentRecords")
public interface RecentRecordsPageMessages {

    @Message
    String title();

    @Message
    String noRecordsFound();
}
