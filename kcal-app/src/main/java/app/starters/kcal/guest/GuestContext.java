package app.starters.kcal.guest;

import jakarta.enterprise.context.RequestScoped;
import lombok.Data;

import java.time.ZoneId;

@Data
@RequestScoped
public class GuestContext {
    String username;
    ZoneId timezone;
    String uid;
}
