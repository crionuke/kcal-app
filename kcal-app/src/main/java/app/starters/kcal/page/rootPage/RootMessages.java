package app.starters.kcal.page.rootPage;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("rootPage")
public interface RootMessages {

    @Message
    String pageTitle();

    @Message
    String pageTitleKcalFit();

    @Message
    String heading();

    @Message
    String headingKcalFit();

    @Message
    String subtitle();

    @Message
    String signIn();

    @Message
    String tryAsGuest();
}
