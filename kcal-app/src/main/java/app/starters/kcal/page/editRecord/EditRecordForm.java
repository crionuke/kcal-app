package app.starters.kcal.page.editRecord;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EditRecordForm {

    @NotNull
    @Positive
    @FormParam("quantity")
    private BigDecimal quantity;
}
