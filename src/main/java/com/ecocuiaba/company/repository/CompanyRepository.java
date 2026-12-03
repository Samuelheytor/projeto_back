package com.ecocuiaba.company.repository;

import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.shared.enums.CompanyStatus;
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

    // Busca geoespacial usando Haversine formula (funciona tanto no H2 quanto PostgreSQL)
    // :lat e :lon são a latitude/longitude do ponto de referência
    // :radiusKm é o raio em quilômetros
    @Query(value = """
            SELECT c.* FROM company c
            JOIN environmental_license el ON el.company_id = c.id
            WHERE c.status = 'APPROVED'
              AND el.status = 'VALID'
              AND el.expiry_date > CURRENT_DATE
              AND (
                  6371 * acos(LEAST(1.0, GREATEST(-1.0,
                      cos(radians(:lat)) * cos(radians(c.latitude)) * cos(radians(c.longitude) - radians(:lon)) +
                      sin(radians(:lat)) * sin(radians(c.latitude))
                  )))
              ) <= :radiusKm
            ORDER BY (
                  6371 * acos(LEAST(1.0, GREATEST(-1.0,
                      cos(radians(:lat)) * cos(radians(c.latitude)) * cos(radians(c.longitude) - radians(:lon)) +
                      sin(radians(:lat)) * sin(radians(c.latitude))
                  )))
              )
            """, nativeQuery = true)
    List<Company> findApprovedNearby(@Param("lat") Double lat, @Param("lon") Double lon, @Param("radiusKm") Double radiusKm);

    // Busca geoespacial com filtro de categoria
    @Query(value = """
            SELECT c.* FROM company c
            JOIN environmental_license el ON el.company_id = c.id
            JOIN company_category cc ON cc.company_id = c.id
            WHERE c.status = 'APPROVED'
              AND el.status = 'VALID'
              AND el.expiry_date > CURRENT_DATE
              AND cc.category_id = :categoryId
              AND cc.accepted = true
              AND (
                  6371 * acos(LEAST(1.0, GREATEST(-1.0,
                      cos(radians(:lat)) * cos(radians(c.latitude)) * cos(radians(c.longitude) - radians(:lon)) +
                      sin(radians(:lat)) * sin(radians(c.latitude))
                  )))
              ) <= :radiusKm
            ORDER BY (
                  6371 * acos(LEAST(1.0, GREATEST(-1.0,
                      cos(radians(:lat)) * cos(radians(c.latitude)) * cos(radians(c.longitude) - radians(:lon)) +
                      sin(radians(:lat)) * sin(radians(c.latitude))
                  )))
              )
            """, nativeQuery = true)
    List<Company> findApprovedNearbyByCategory(@Param("lat") Double lat, @Param("lon") Double lon, @Param("radiusKm") Double radiusKm, @Param("categoryId") Long categoryId);

    // Para admin: listar todas com paginação e filtros
    @Query("SELECT c FROM Company c JOIN FETCH c.user WHERE (:status IS NULL OR c.status = :status) ORDER BY c.createdAt DESC")
    Page<Company> findAllWithFilters(@Param("status") CompanyStatus status, Pageable pageable);
}