package com.ecocuiaba.company.repository;

import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.shared.enums.CompanyStatus;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByCnpj(String cnpj);

    Optional<Company> findByUserId(Long userId);

    List<Company> findByStatus(CompanyStatus status);

    @Query("SELECT c FROM Company c JOIN FETCH c.user WHERE c.id = :id")
    Optional<Company> findByIdWithUser(@Param("id") Long id);

    // Busca geoespacial: empresas aprovadas com licença válida dentro do raio
    @Query(value = """
            SELECT c.* FROM company c
            JOIN environmental_license el ON el.company_id = c.id
            WHERE c.status = 'APPROVED'
              AND el.status = 'VALID'
              AND el.expiry_date > CURRENT_DATE
              AND ST_DWithin(c.location, :point, :radiusMeters)
            ORDER BY ST_Distance(c.location, :point)
            """, nativeQuery = true)
    List<Company> findApprovedNearby(@Param("point") Point point, @Param("radiusMeters") Double radiusMeters);

    // Busca geoespacial com filtro de categoria
    @Query(value = """
            SELECT DISTINCT c.*, ST_Distance(c.location, :point) as distance FROM company c
            JOIN environmental_license el ON el.company_id = c.id
            JOIN company_category cc ON cc.company_id = c.id
            WHERE c.status = 'APPROVED'
              AND el.status = 'VALID'
              AND el.expiry_date > CURRENT_DATE
              AND cc.category_id = :categoryId
              AND cc.accepted = true
              AND ST_DWithin(c.location, :point, :radiusMeters)
            ORDER BY distance
            """, nativeQuery = true)
    List<Company> findApprovedNearbyByCategory(@Param("point") Point point, @Param("radiusMeters") Double radiusMeters, @Param("categoryId") Long categoryId);

    // Para admin: listar todas com paginação e filtros
    @Query("SELECT c FROM Company c JOIN FETCH c.user WHERE (:status IS NULL OR c.status = :status) ORDER BY c.createdAt DESC")
    Page<Company> findAllWithFilters(@Param("status") CompanyStatus status, Pageable pageable);
}