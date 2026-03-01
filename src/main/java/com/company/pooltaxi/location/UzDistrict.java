package com.company.pooltaxi.location;

import com.company.pooltaxi.common.model.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "uz_districts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_uz_districts_region_name_uz", columnNames = {"region_id", "name_uz"})
})
public class UzDistrict extends AuditableEntity {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "region_id", nullable = false)
    private UzRegion region;

    @Column(nullable = false, length = 160)
    private String nameUz;

    @Column(nullable = false, length = 160)
    private String nameEn;

    @Column(length = 160)
    private String nameRu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UzDistrictType type;

    public UUID getId() {
        return id;
    }

    public UzRegion getRegion() {
        return region;
    }

    public void setRegion(UzRegion region) {
        this.region = region;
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

    public UzDistrictType getType() {
        return type;
    }

    public void setType(UzDistrictType type) {
        this.type = type;
    }
}
