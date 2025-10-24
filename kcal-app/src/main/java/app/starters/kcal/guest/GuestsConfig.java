package app.starters.kcal.guest;

import io.smallrye.config.ConfigMapping;
import jakarta.validation.constraints.NotBlank;

@ConfigMapping(prefix = "kcal.guests")
public interface GuestsConfig {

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
