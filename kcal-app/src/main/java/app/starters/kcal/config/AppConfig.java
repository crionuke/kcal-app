package app.starters.kcal.config;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "kcal.app")
public interface AppConfig {

    boolean standalone();

    boolean logHeaders();
}
