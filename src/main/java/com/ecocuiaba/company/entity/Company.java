package com.ecocuiaba.company.entity;

import com.ecocuiaba.shared.enums.CompanyStatus;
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
@Table(name = "company")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToOne(mappedBy = "company", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private EnvironmentalLicense environmentalLicense;

    @Column(name = "corporate_name", nullable = false, length = 255)
    private String corporateName;

    @Column(nullable = false, unique = true, length = 18)
    private String cnpj;

    @Column(name = "trade_name", length = 255)
    private String tradeName;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    // Campos para H2 (sem PostGIS) - latitude/longitude como Double
    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    // Campo para PostgreSQL/PostGIS (produção) - mantido para compatibilidade
    // No H2, este campo será ignorado (ddl-auto: create-drop não criará coluna geometry)
    @Transient
    private Point location;

    @Column(name = "service_radius_km", nullable = false, precision = 6, scale = 2)
    private BigDecimal serviceRadiusKm = BigDecimal.valueOf(10.0);

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CompanyStatus status = CompanyStatus.PENDING_APPROVAL;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Métodos auxiliares para compatibilidade
    public Point getLocation() {
        if (location != null) return location;
        if (latitude != null && longitude != null) {
            // Criar Point apenas se necessário (ex: para serialização)
            return null; // Será preenchido pelo service se necessário
        }
        return null;
    }

    public void setLocation(Point location) {
        this.location = location;
        if (location != null) {
            this.latitude = location.getY();
            this.longitude = location.getX();
        }
    }
}