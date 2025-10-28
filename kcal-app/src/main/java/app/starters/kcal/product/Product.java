package app.starters.kcal.product;

import app.starters.kcal.entity.BaseEntity;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.product.ProductDto;
import app.starters.schema.kcal.product.ProductIcon;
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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnergyBase base;

    @Column
    private String brand;

    @Column(precision = 21, scale = 4)
    private BigDecimal carbs;

    @Column(precision = 21, scale = 4)
    private BigDecimal proteins;

    @Column(precision = 21, scale = 4)
    private BigDecimal fats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductIcon icon;

    @Column(nullable = false)
    private Boolean published;

    public ProductDto toDto() {
        final var dto = new ProductDto();
        dto.id = getId();
        dto.createdAt = getCreatedAt();
        dto.createdBy = getCreatedBy();
        dto.updatedAt = getUpdatedAt();
        dto.deleted = getDeleted();
        dto.title = title;
        dto.energy = energy;
        dto.base = base;
        dto.brand = brand;
        dto.carbs = carbs;
        dto.proteins = proteins;
        dto.fats = fats;
        dto.icon = icon;
        dto.published = published;

        return dto;
    }
}
