package com.ecocuiaba.company.service;

import com.ecocuiaba.company.dto.CompanyResponse;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.entity.EnvironmentalLicense;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.company.repository.EnvironmentalLicenseRepository;
import com.ecocuiaba.exception.ResourceNotFoundException;
import com.ecocuiaba.shared.enums.CompanyStatus;
import com.ecocuiaba.shared.enums.LicenseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AdminCompanyService {

    private final CompanyRepository companyRepository;
    private final EnvironmentalLicenseRepository licenseRepository;

    @Transactional(readOnly = true)
    public Page<CompanyResponse> getAllCompanies(CompanyStatus status, Pageable pageable) {
        return companyRepository.findAllWithFilters(status, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public CompanyResponse approveCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));

        if (company.getStatus() == CompanyStatus.APPROVED) {
            throw new IllegalStateException("Company is already approved");
        }

        // Verificar se licença é válida
        EnvironmentalLicense license = licenseRepository.findByCompanyId(company.getId())
                .orElseThrow(() -> new IllegalStateException("Company has no environmental license"));

        if (!license.isValid()) {
            throw new IllegalStateException("Cannot approve company with invalid or expired license");
        }

        company.setStatus(CompanyStatus.APPROVED);
        company.setRejectionReason(null);
        companyRepository.save(company);
        return mapToResponse(company);
    }

    @Transactional
    public CompanyResponse rejectCompany(Long id, String reason) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));

        company.setStatus(CompanyStatus.REJECTED);
        company.setRejectionReason(reason);
        companyRepository.save(company);
        return mapToResponse(company);
    }

    @Transactional
    public CompanyResponse suspendCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));

        company.setStatus(CompanyStatus.SUSPENDED);
        companyRepository.save(company);
        return mapToResponse(company);
    }

    private CompanyResponse mapToResponse(Company company) {
        // Similar ao CompanyService.mapToResponse mas sem verificar licença
        return CompanyResponse.builder()
                .id(company.getId())
                .corporateName(company.getCorporateName())
                .cnpj(company.getCnpj())
                .tradeName(company.getTradeName())
                .address(company.getAddress())
                .latitude(company.getLocation().getY())
                .longitude(company.getLocation().getX())
                .serviceRadiusKm(company.getServiceRadiusKm())
                .status(company.getStatus())
                .rejectionReason(company.getRejectionReason())
                .createdAt(company.getCreatedAt())
                .build();
    }
}