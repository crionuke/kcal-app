package app.starters.kcal.page;

import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;
import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

import java.math.BigDecimal;

@MessageBundle("enum")
public interface EnumMessages {

    @Message
    String mealType(MealType mealType);

    @Message
    String energyBase(EnergyBase energyBase);
}
