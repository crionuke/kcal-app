package app.starters.kcal.service;

import app.starters.kcal.error.InvalidTZ;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@ApplicationScoped
public class TimeZoneService {

    public ZoneId parseTZ(final String tz) {
        final ZoneId zoneId;
        if (tz == null) {
            zoneId = ZoneId.systemDefault();
        } else {
            try {
                zoneId = ZoneId.of(tz);
            } catch (Exception e) {
                throw new InvalidTZ(tz);
            }
        }

        return zoneId;
    }

    public OffsetDateTime parseDate(final LocalDate localDate, final ZoneId zoneId) {
        final OffsetDateTime dateTime;
        if (localDate == null) {
            dateTime = OffsetDateTime.now(zoneId);
        } else {
            dateTime = localDate.atStartOfDay(zoneId).toOffsetDateTime();
        }

        return dateTime;
    }
}
