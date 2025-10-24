package app.starters.kcal.page.newProduct;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("newProduct")
public interface NewProductPageMessages {

    @Message
    String title();

    @Message
    String titlePlaceholder();

    @Message
    String brandPlaceholder();

    @Message
    String carbsLabel();

    @Message
    String proteinLabel();

    @Message
    String fatsLabel();
}
