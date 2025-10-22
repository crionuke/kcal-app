package app.starters.kcal.goal;

import app.starters.kcal.entity.BaseEntity;
import app.starters.schema.kcal.goal.GoalDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Table(name = "kcal_goal", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"created_by", "day_date"})
})
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
public class Goal extends BaseEntity {

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @ToString.Include
    @Column(name = "day_date", nullable = false)
    private LocalDate dayDate;

    @Column(name = "goal_value", nullable = false, precision = 21, scale = 4)
    private BigDecimal goalValue;

    public GoalDto toDto() {
        final var dto = new GoalDto();
        dto.id = getId();
        dto.createdAt = getCreatedAt();
        dto.createdBy = getCreatedBy();
        dto.updatedAt = getUpdatedAt();
        dto.deleted = getDeleted();
        dto.dayDate = dayDate;
        dto.goalValue = goalValue;

        return dto;
    }
}
