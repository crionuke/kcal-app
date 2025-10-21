package app.starters.kcal.product;

import app.starters.kcal.entity.BaseEntity;
import app.starters.schema.kcal.product.ProductDto;
import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@Table(name = "kcal_product")
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
public class Product extends BaseEntity {

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @ToString.Include
    @Column(nullable = false)
    private String title;

    @Column(nullable = false, precision = 21, scale = 4)
    private BigDecimal energy;

    @Column
    private String brand;

    @Column(precision = 21, scale = 4)
    private BigDecimal weight;

    @Enumerated(EnumType.STRING)
    @Column(name = "weight_unit")
    private WeightUnit weightUnit;

    @Column
    private Integer servings;

    @Enumerated(EnumType.STRING)
    @Column(name = "serving_unit")
    private ServingUnit servingUnit;

    @Column(precision = 21, scale = 4)
    private BigDecimal volume;

    @Enumerated(EnumType.STRING)
    @Column(name = "volume_unit")
    private VolumeUnit volumeUnit;

    @Column(precision = 21, scale = 4)
    private BigDecimal carbs;

    @Column(precision = 21, scale = 4)
    private BigDecimal proteins;

    @Column(precision = 21, scale = 4)
    private BigDecimal fats;

    public ProductDto toDto() {
        final var dto = new ProductDto();
        dto.id = getId();
        dto.createdAt = getCreatedAt();
        dto.createdBy = getCreatedBy();
        dto.updatedAt = getUpdatedAt();
        dto.deleted = getDeleted();
        dto.title = title;
        dto.energy = energy;
        dto.brand = brand;
        dto.weight = weight;
        dto.weightUnit = weightUnit;
        dto.servings = servings;
        dto.servingUnit = servingUnit;
        dto.volume = volume;
        dto.volumeUnit = volumeUnit;
        dto.carbs = carbs;
        dto.proteins = proteins;
        dto.fats = fats;

        return dto;
    }
}
