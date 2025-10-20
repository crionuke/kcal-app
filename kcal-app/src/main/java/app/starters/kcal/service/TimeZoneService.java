package app.starters.kcal.service;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@ApplicationScoped
public class TimeZoneService {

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
