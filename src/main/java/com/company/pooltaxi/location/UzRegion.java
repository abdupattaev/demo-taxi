package com.company.pooltaxi.location;

import com.company.pooltaxi.common.model.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "uz_regions")
public class UzRegion extends AuditableEntity {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(nullable = false, length = 160, unique = true)
    private String nameUz;

    @Column(nullable = false, length = 160, unique = true)
    private String nameEn;

    @Column(length = 160)
    private String nameRu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UzRegionType type;

    public UUID getId() {
        return id;
    }

    public String getNameUz() {
        return nameUz;
    }

    public void setNameUz(String nameUz) {
        this.nameUz = nameUz;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getNameRu() {
        return nameRu;
    }

    public void setNameRu(String nameRu) {
        this.nameRu = nameRu;
    }

    public UzRegionType getType() {
        return type;
    }

    public void setType(UzRegionType type) {
        this.type = type;
    }
}
