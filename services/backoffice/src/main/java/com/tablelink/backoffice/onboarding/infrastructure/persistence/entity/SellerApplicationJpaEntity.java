package com.tablelink.backoffice.onboarding.infrastructure.persistence.entity;

import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Getter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "application")
@SQLDelete(sql = "UPDATE application SET deleted_at= NOW() WHERE id =?")
@SQLRestriction("deleted_at IS NULL")
public class SellerApplicationJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sellerId;

    private Long registrationNumber;

    private String businessName;

    private String owner;

    private String address;

    private String contactNumber;

    private String email;

    private SellerApplicationStatus status;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void updateBusinessInfo(
            Long registrationNumber,
            String businessName,
            String owner,
            String address,
            String contactNumber,
            String email,
            LocalDateTime updatedAt
    ) {
        this.registrationNumber = registrationNumber;
        this.businessName = businessName;
        this.owner = owner;
        this.address = address;
        this.contactNumber = contactNumber;
        this.email = email;
        this.updatedAt = updatedAt;
    }

    public void applyStatus(SellerApplicationStatus status, LocalDateTime updatedAt) {
        this.status = status;
        this.updatedAt = updatedAt;
    }
}
