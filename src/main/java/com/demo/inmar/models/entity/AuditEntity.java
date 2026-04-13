package com.demo.inmar.models.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditEntity<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1l;

    @Column(name = "created_dt", updatable = false)
    @CreatedDate
    protected Date createdDateTime;

    @Column(name = "created_by", updatable = false)
    protected String createdBy;

    @Column(name = "updated_dt")
    @CreatedDate
    protected Date updatedDateTime;

    @Column(name = "updated_by")
    protected String updatedBy;

    @PrePersist
    protected void onCreated() {
        if (this.createdBy == null) {
            this.createdBy = "SYS";
        }

        if (this.createdDateTime == null) {
            this.createdDateTime = new Date();
        }

        if (this.updatedBy == null) {
            this.updatedBy = "SYS_UPD";
        }

        if (this.updatedDateTime == null) {
            this.updatedDateTime = new Date();
        }
    }
}
