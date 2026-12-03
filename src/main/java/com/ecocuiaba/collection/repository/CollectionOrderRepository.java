package com.ecocuiaba.collection.repository;

import com.ecocuiaba.collection.entity.CollectionOrder;
import com.ecocuiaba.shared.enums.CollectionStatus;
import com.ecocuiaba.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollectionOrderRepository extends JpaRepository<CollectionOrder, Long> {

    Page<CollectionOrder> findByCitizenId(Long citizenId, Pageable pageable);

    Page<CollectionOrder> findByCitizenIdAndStatus(Long citizenId, CollectionStatus status, Pageable pageable);

    List<CollectionOrder> findByCompanyId(Long companyId);

    Page<CollectionOrder> findByCompanyIdAndStatus(Long companyId, CollectionStatus status, Pageable pageable);

    @Query("SELECT o FROM CollectionOrder o JOIN FETCH o.citizen JOIN FETCH o.category LEFT JOIN FETCH o.company WHERE o.id = :id")
    Optional<CollectionOrder> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT o FROM CollectionOrder o WHERE o.company.id = :companyId AND o.status IN (:statuses)")
    List<CollectionOrder> findByCompanyIdAndStatusIn(@Param("companyId") Long companyId, @Param("statuses") List<CollectionStatus> statuses);

    // Para relatórios admin
    @Query("SELECT COUNT(o) FROM CollectionOrder o WHERE o.status = :status")
    Long countByStatus(@Param("status") CollectionStatus status);

    @Query("SELECT SUM(o.weightKg) FROM CollectionOrder o WHERE o.status = 'COMPLETED' AND o.category.id = :categoryId")
    java.math.BigDecimal sumWeightByCategory(@Param("categoryId") Long categoryId);

    @Query("SELECT SUM(o.weightKg) FROM CollectionOrder o WHERE o.status = 'COMPLETED' AND o.company.id = :companyId")
    java.math.BigDecimal sumWeightByCompany(@Param("companyId") Long companyId);
}