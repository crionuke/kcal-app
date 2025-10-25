package app.starters.kcal.page.mergeGuest;

import jakarta.ws.rs.FormParam;
import lombok.Data;

@Data
public class MergeGuestForm {

    @FormParam("transfer")
    private boolean transfer;
}
