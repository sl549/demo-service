package com.demo.inmar.models.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Table(name = "location")
@AllArgsConstructor
@Entity
@NoArgsConstructor
@Getter
@Setter
public class LocationEntity extends AuditEntity<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "l_id")
    private Long lId;

    @Column(name = "location_id", unique = true, length = 20)
    private String locationId;

    @Column(name = "location_code", length = 50)
    private String locationCode;

    @Column(name = "location_desc")
    private String locationDescription;

    @OneToMany(mappedBy = "location", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DepartmentEntity> departments;
}
