package app.starters.kcal.guest;

import app.starters.kcal.entity.BaseEntity;
import app.starters.schema.kcal.guest.GuestDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.ZoneId;

@Entity
@Getter
@Setter
@Table(name = "kcal_guest")
@ToString(callSuper = true)
public class Guest extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String uid;

    @Column(nullable = false)
    private ZoneId timezone;

    public GuestDto toDto() {
        final var dto = new GuestDto();
        dto.id = getId();
        dto.revision = getRevision();
        dto.createdAt = getCreatedAt();
        dto.updatedAt = getUpdatedAt();
        dto.deleted = getDeleted();
        dto.uid = uid;
        dto.timezone = timezone;

        return dto;
    }
}
