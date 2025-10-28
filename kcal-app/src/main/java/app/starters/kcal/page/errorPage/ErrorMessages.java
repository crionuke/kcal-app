package app.starters.kcal.page.errorPage;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("errorPage")
public interface ErrorMessages {

    @Message
    String errorTitle();

    @Message
    String backToHome();

    @Message
    String errorOccurred();
}
