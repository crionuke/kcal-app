package app.starters.kcal.guest;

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

    public Guest getOrCreateGuest(final String uid) {
        return guestRepository.findByUid(uid)
                .orElseGet(() -> {
                    final var newGuest = new Guest();
                    newGuest.setUid(uid);
                    newGuest.setTimezone(ZoneId.of("UTC"));

                    guestRepository.persistAndFlush(newGuest);
                    log.info("Created new guest for uid: {}", uid);

                    return newGuest;
                });
    }
}
