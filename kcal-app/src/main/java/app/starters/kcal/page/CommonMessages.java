package app.starters.kcal.page;

import app.starters.schema.kcal.record.MealType;
import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("common")
public interface CommonMessages {

    @Message
    String defaultTitle();

    @Message
    String appName();

    @Message
    String appNameKcalFit();

    @Message
    String logout();

    @Message
    String signIn();

    @Message
    String footerText();

    @Message
    String footerTextKcalFit();

    @Message
    String previous();

    @Message
    String next();

    @Message
    String add();

    @Message
    String save();

    @Message
    String update();

    @Message
    String delete();

    @Message
    String create();

    @Message
    String search();

    @Message
    String newProduct();

    @Message
    String recent();

    @Message
    String product();

    @Message
    String date();

    @Message
    String meal();

    @Message
    String quantity();

    @Message
    String brand();

    @Message
    String energy();

    @Message
    String base();

    @Message
    String title();

    @Message
    String addRecord();

    @Message
    String required();

    @Message
    String titleRequired();

    @Message
    String energyRequired();

    @Message
    String baseRequired();

    @Message
    String quantityRequired();

    @Message
    String display(MealType mealType);

    @Message
    String instantRecord();
}
