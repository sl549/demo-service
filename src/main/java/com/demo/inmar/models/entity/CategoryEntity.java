package com.demo.inmar.models.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "category")
@AllArgsConstructor
@Entity
@NoArgsConstructor
@Getter
@Setter
public class CategoryEntity extends AuditEntity<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "c_id")
    private Long cId;

    @Column(name = "category_id", nullable = false, unique = true, length = 20)
    private String categoryId;

    @Column(name = "category_code", nullable = false, length = 50)
    private String categoryCode;

    @Column(name = "category_desc", nullable = false, length = 255)
    private String categoryDesc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "d_id", nullable = false, foreignKey = @ForeignKey(name = "fk_category_department"))
    private DepartmentEntity department;

}