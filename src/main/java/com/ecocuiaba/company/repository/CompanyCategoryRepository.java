package com.ecocuiaba.company.repository;

import com.ecocuiaba.company.entity.CompanyCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyCategoryRepository extends JpaRepository<CompanyCategory, Long> {

    List<CompanyCategory> findByCompanyId(Long companyId);

    Optional<CompanyCategory> findByCompanyIdAndCategoryId(Long companyId, Long categoryId);

    void deleteByCompanyId(Long companyId);
}