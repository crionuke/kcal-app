package app.starters.kcal.page.mainPage;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("mainPage")
public interface MainPageMessages {

    @Message
    String consumedGoal();

    @Message
    String consumedGoalAriaLabel();

    @Message
    String consumedGoalHint();

    @Message
    String changeGoalTitle();

    @Message
    String remaining();

    @Message
    String remainingAriaLabel();

    @Message
    String remainingText();

    @Message
    String macronutrientRatio();

    @Message
    String carbs();

    @Message
    String protein();

    @Message
    String fat();

    @Message
    String macronutrientDistributionAriaLabel();

    @Message
    String basedOnTotalConsumed();

    @Message
    String kcal();

    @Message
    String grams();

    @Message
    String subtotal();

    @Message
    String qty();

    @Message
    String kcalPerUnit();
}
