package app.starters.kcal.extenstion;

import app.starters.kcal.page.EnumMessages;
import app.starters.schema.kcal.product.EnergyBase;
import io.quarkus.qute.TemplateExtension;
import io.quarkus.qute.i18n.MessageBundles;

import java.math.BigDecimal;

public class BigDecimalExtensions {

    @TemplateExtension
    public static String display(final BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    @TemplateExtension
    public static String display(final BigDecimal value, final EnergyBase base) {
        return "%s %s".formatted(
                BigDecimalExtensions.display(value),
                MessageBundles.get(EnumMessages.class).energyBase(base).toLowerCase());
    }
}
