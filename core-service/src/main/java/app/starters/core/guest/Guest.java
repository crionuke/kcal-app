package app.starters.core.guest;

import app.starters.core.entity.BaseEntity;
import app.starters.schema.core.guest.GuestDto;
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
@Table(name = "core_guest")
@ToString(callSuper = true)
public class Guest extends BaseEntity {

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(nullable = false, unique = true)
    private String uid;

    @Column(nullable = false)
    private ZoneId timezone;

    public GuestDto toDto() {
        final var dto = new GuestDto();
        dto.id = getId();
        dto.createdAt = getCreatedAt();
        dto.createdBy = getCreatedBy();
        dto.updatedAt = getUpdatedAt();
        dto.deleted = getDeleted();
        dto.uid = uid;
        dto.timezone = timezone;

        return dto;
    }
}
