package com.ecocuiaba.company.repository;

import com.ecocuiaba.company.entity.EnvironmentalLicense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EnvironmentalLicenseRepository extends JpaRepository<EnvironmentalLicense, Long> {

    Optional<EnvironmentalLicense> findByCompanyId(Long companyId);
}