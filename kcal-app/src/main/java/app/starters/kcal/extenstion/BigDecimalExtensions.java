package app.starters.kcal.extenstion;

import io.quarkus.qute.TemplateExtension;

import java.math.BigDecimal;

public class BigDecimalExtensions {

    @TemplateExtension
    public static String display(final BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
