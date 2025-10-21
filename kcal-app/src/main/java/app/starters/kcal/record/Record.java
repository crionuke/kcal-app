package app.starters.kcal.record;

import app.starters.kcal.entity.BaseEntity;
import app.starters.kcal.product.Product;
import app.starters.schema.kcal.record.MealType;
import app.starters.schema.kcal.record.RecordDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Table(name = "kcal_record")
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
public class Record extends BaseEntity {

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, precision = 21, scale = 4)
    private BigDecimal quantity;

    @ToString.Include
    @Column(name = "day_date", nullable = false)
    private LocalDate dayDate;

    @ToString.Include
    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false)
    private MealType mealType;

    public RecordDto toDto() {
        final var dto = new RecordDto();
        dto.id = getId();
        dto.createdAt = getCreatedAt();
        dto.createdBy = getCreatedBy();
        dto.updatedAt = getUpdatedAt();
        dto.deleted = getDeleted();
        dto.product = product.toDto();
        dto.quantity = quantity;
        dto.dayDate = dayDate;
        dto.mealType = mealType;

        return dto;
    }
}
