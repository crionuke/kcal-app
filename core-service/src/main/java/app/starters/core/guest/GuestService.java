package app.starters.core.guest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneId;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class GuestService {

    final GuestRepository guestRepository;

    public Guest getByUid(final String uid) {
        return guestRepository.findByUidRequired(uid);
    }

    public Guest create(final String uid,
                        final ZoneId zoneId,
                        final String createdBy) {
        final var guestOptional = guestRepository.findByUid(uid);
        if (guestOptional.isPresent()) {
            return guestOptional.get();
        }

        final var guest = new Guest();
        guest.setCreatedBy(createdBy);
        guest.setUid(uid);
        guest.setTimezone(zoneId);

        guestRepository.persist(guest);
        log.info("Created new guest for uid: {}", uid);
        return guest;
    }

    public void deleteByUid(final String uid) {
        final var guest = guestRepository.findByUidRequired(uid);
        guest.setDeleted(true);
        guestRepository.persist(guest);
        log.info("Deleted guest with uid: {}", uid);
    }
}
