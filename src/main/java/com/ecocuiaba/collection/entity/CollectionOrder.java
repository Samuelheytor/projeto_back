package com.ecocuiaba.collection.entity;

import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.shared.enums.CollectionStatus;
import com.ecocuiaba.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "collection_order")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollectionOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id", nullable = false)
    private User citizen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Campos para H2 (sem PostGIS) - latitude/longitude como Double
    @Column(name = "pickup_latitude", nullable = false)
    private Double pickupLatitude;

    @Column(name = "pickup_longitude", nullable = false)
    private Double pickupLongitude;

    // Campo para PostgreSQL/PostGIS (produção) - mantido para compatibilidade
    @Transient
    private Point pickupLocation;

    @Column(name = "pickup_address", nullable = false, columnDefinition = "TEXT")
    private String pickupAddress;

    @Column(name = "preferred_date")
    private Instant preferredDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CollectionStatus status = CollectionStatus.REQUESTED;

    @Column(name = "weight_kg", precision = 10, scale = 3)
    private BigDecimal weightKg;

    private Integer quantity;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Métodos auxiliares para compatibilidade
    public Point getPickupLocation() {
        if (pickupLocation != null) return pickupLocation;
        if (pickupLatitude != null && pickupLongitude != null) {
            return null; // Será preenchido pelo service se necessário
        }
        return null;
    }

    public void setPickupLocation(Point pickupLocation) {
        this.pickupLocation = pickupLocation;
        if (pickupLocation != null) {
            this.pickupLatitude = pickupLocation.getY();
            this.pickupLongitude = pickupLocation.getX();
        }
    }
}