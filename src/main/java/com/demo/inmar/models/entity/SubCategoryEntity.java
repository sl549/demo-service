package com.demo.inmar.models.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Table(name = "sub_category")
@AllArgsConstructor
@Entity
@NoArgsConstructor
@Getter
@Setter
public class SubCategoryEntity extends AuditEntity<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sc_id")
    private Long scId;

    @Column(name = "subcategory_id", nullable = false, unique = true, length = 20)
    private String subcategoryId;

    @Column(name = "subcategory_code", nullable = false, length = 50)
    private String subcategoryCode;

    @Column(name = "subcategory_desc", nullable = false, length = 255)
    private String subcategoryDesc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "c_id", nullable = false, foreignKey = @ForeignKey(name = "fk_subcategory_category"))
    private CategoryEntity category;

}