package com.demo.inmar.models.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "department")
@AllArgsConstructor
@Entity
@NoArgsConstructor
@Getter
@Setter
public class DepartmentEntity extends AuditEntity<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "d_id")
    private Long dId;

    @Column(name = "department_id", nullable = false, unique = true, length = 20)
    private String departmentId;

    @Column(name = "department_code", nullable = false, length = 50)
    private String departmentCode;

    @Column(name = "department_desc", nullable = false, length = 255)
    private String departmentDesc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "l_id", nullable = false)
    private LocationEntity location;


}