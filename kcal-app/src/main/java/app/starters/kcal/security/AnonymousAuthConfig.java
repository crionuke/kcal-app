package app.starters.kcal.security;

import io.smallrye.config.ConfigMapping;

import java.util.Optional;

@ConfigMapping(prefix = "kcal.auth.anonymous")
public interface AnonymousAuthConfig {

    boolean enabled();

    CookieConfig cookie();

    interface CookieConfig {
        String name();

        int maxAge();

        Optional<String> secret();
    }
}
