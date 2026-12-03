package com.ecocuiaba.point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import com.ecocuiaba.shared.enums.CompanyStatus;
import com.ecocuiaba.shared.enums.LicenseStatus;

public interface CollectionPointRepository extends JpaRepository<CollectionPoint,Long> {
    List<CollectionPoint> findByCompanyIdOrderByNameAsc(Long companyId);
    Optional<CollectionPoint> findByIdAndCompanyId(Long id,Long companyId);
    @Query("""
        SELECT DISTINCT p FROM CollectionPoint p JOIN p.company c
        JOIN c.environmentalLicense l JOIN p.categories cat
        WHERE p.active = true AND c.status = :companyStatus AND l.status = :licenseStatus
        AND l.expiryDate > CURRENT_DATE
        AND EXISTS (SELECT cc.id FROM CompanyCategory cc WHERE cc.company = c AND cc.category = cat AND cc.accepted = true)
        AND (:categoryId IS NULL OR cat.id = :categoryId)
        AND (LOWER(p.name) LIKE :pattern OR LOWER(p.address) LIKE :pattern
          OR LOWER(p.neighborhood) LIKE :pattern OR LOWER(p.city) LIKE :pattern)
        ORDER BY p.name
        """)
    List<CollectionPoint> search(@Param("pattern") String pattern,@Param("categoryId") Long categoryId,
        @Param("companyStatus") CompanyStatus companyStatus,@Param("licenseStatus") LicenseStatus licenseStatus);
}
