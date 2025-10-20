package app.starters.core.guest;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class GuestRepository implements PanacheRepository<Guest> {

    public Optional<Guest> findByUid(final String uid) {
        return find("uid", uid)
                .singleResultOptional();
    }

    public Guest findByUidRequired(final String uid) {
        return findByUid(uid)
                .orElseThrow(() -> new GuestNotFound(uid));
    }
}
