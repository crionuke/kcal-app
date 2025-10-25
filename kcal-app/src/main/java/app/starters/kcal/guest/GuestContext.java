package app.starters.kcal.guest;

import jakarta.enterprise.context.RequestScoped;
import lombok.Builder;
import lombok.Data;

import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicReference;

@Data
@RequestScoped
public class GuestContext {

    final AtomicReference<Context> reference;

    public GuestContext() {
        reference = new AtomicReference<>();
    }

    public Context get() {
        return reference.get();
    }

    void set(final Context context) {
        reference.set(context);
    }

    @Builder
    public record Context(String username,
                          ZoneId timezone,
                          String uid,
                          boolean newlyCreated) {
    }
}
