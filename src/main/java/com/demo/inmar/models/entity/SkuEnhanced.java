package com.demo.inmar.models.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "sku_enhanced")
@AllArgsConstructor
@Entity
@NoArgsConstructor
@Getter
@Setter
public class SkuEnhanced extends AuditEntity<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sku")
    private Long sku;

    @Column(name = "sku_name", nullable = false, length = 100)
    private String skuName;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "department", length = 255)
    private String department;

    @Column(name = "category", length = 255)
    private String category;

    @Column(name = "subcategory", length = 255)
    private String subcategory;

}
