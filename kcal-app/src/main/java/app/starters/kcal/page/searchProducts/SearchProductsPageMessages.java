package app.starters.kcal.page.searchProducts;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle("searchProducts")
public interface SearchProductsPageMessages {

    @Message
    String title();

    @Message
    String searchPlaceholder();

    @Message
    String searchAriaLabel();

    @Message
    String noProductsFound(String phrase);

    @Message
    String enterSearchPhrase();
}
