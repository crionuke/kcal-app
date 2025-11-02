package app.starters.kcal.guest;

import io.smallrye.config.ConfigMapping;
import jakarta.validation.constraints.NotBlank;

@ConfigMapping(prefix = "kcal.guest")
public interface GuestConfig {

    boolean enabled();

    CookieConfig cookie();

    interface CookieConfig {

        @NotBlank
        String name();

        int maxAge();

        @NotBlank
        String secret();

        boolean secure();
    }
}
