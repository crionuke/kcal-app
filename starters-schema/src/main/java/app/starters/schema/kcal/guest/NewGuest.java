package app.starters.schema.kcal.guest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZoneId;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewGuest {

    @NotBlank
    @Size(max = 36)
    public String uid;

    @NotNull
    public ZoneId timezone;
}
