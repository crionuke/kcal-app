package app.starters.kcal.security;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

import java.util.Optional;

/**
 * Configuration properties for anonymous authentication.
 */
@ConfigMapping(prefix = "kcal.auth.anonymous")
public interface AnonymousAuthConfig {

    /**
     * Whether anonymous authentication is enabled.
     */
    @WithDefault("false")
    boolean enabled();

    /**
     * Cookie configuration.
     */
    CookieConfig cookie();

    interface CookieConfig {
        /**
         * Name of the cookie used for anonymous sessions.
         */
        @WithDefault("anon-session")
        String name();

        /**
         * Maximum age of the cookie in seconds (default: 30 days).
         */
        @WithDefault("2592000")
        int maxAge();

        /**
         * Secret used for HMAC signing of cookies.
         * Should be provided via environment variable.
         */
        Optional<String> secret();
    }
}
