package app.starters.kcal.extension;

import io.quarkus.qute.TemplateExtension;

import java.time.ZoneId;

@TemplateExtension
public class ZoneIdExtensions {

    static String toString(final ZoneId tz) {
        return tz.toString();
    }
}
