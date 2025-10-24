package app.starters.kcal.page.changeGoal;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("changeGoal")
public interface ChangeGoalMessages {

    @Message
    String title();

    @Message
    String goalValueLabel();

    @Message
    String goalValuePlaceholder();

    @Message
    String goalValueRequired();
}
