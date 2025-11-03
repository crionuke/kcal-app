package app.starters.kcal.page.editRecord;

import jakarta.ws.rs.FormParam;
import lombok.Data;

@Data
public class EditRecordForm {

    @FormParam("quantity")
    private String quantity;

    @FormParam("energy")
    private String energy;
}
