package app.starters.kcal.branding;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "kcal.branding")
public interface BrandingConfig {

    boolean kcalFit();
}
