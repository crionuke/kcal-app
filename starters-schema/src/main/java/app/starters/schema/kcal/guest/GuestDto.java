package app.starters.schema.kcal.guest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.time.ZoneId;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestDto {

    public Long id;
    public Long revision;
    public OffsetDateTime createdAt;
    public OffsetDateTime updatedAt;
    public Boolean deleted;
    public ZoneId timezone;
    public String uid;
}
