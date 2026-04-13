package com.demo.inmar.models.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "sku")
@AllArgsConstructor
@Entity
@NoArgsConstructor
@Getter
@Setter
public class SkuEntity extends AuditEntity<String> {

    @Id
    @Column(name = "sku_id")
    private Long skuId;

    @Column(name = "sku_name", nullable = false, length = 100)
    private String skuName;

    @Column(name = "sku_desc", length = 255)
    private String skuDesc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "l_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sku_location"))
    private LocationEntity location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "d_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sku_department"))
    private DepartmentEntity department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "c_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sku_category"))
    private CategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sc_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sku_subcategory"))
    private SubCategoryEntity subcategory;

}