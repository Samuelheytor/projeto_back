package com.ecocuiaba.company.service;

import com.ecocuiaba.category.dto.CategoryResponse;
import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.company.dto.CompanyResponse;
import com.ecocuiaba.company.dto.EnvironmentalLicenseResponse;
import com.ecocuiaba.company.dto.NearbyCompanyRequest;
import com.ecocuiaba.company.dto.UpdateCompanyRequest;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.entity.CompanyCategory;
import com.ecocuiaba.company.entity.EnvironmentalLicense;
import com.ecocuiaba.company.repository.CompanyCategoryRepository;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.company.repository.EnvironmentalLicenseRepository;
import com.ecocuiaba.exception.CompanyNotEligibleException;
import com.ecocuiaba.exception.ResourceNotFoundException;
import com.ecocuiaba.shared.enums.CompanyStatus;
import com.ecocuiaba.shared.enums.LicenseStatus;
import com.ecocuiaba.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final EnvironmentalLicenseRepository licenseRepository;
    private final CompanyCategoryRepository companyCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<CompanyResponse> findNearby(NearbyCompanyRequest request) {
        Double radiusKm = request.getRadiusKm();

        List<Company> companies;
        if (request.getCategoryId() != null) {
            companies = companyRepository.findApprovedNearbyByCategory(
                    request.getLatitude(), request.getLongitude(), radiusKm, request.getCategoryId());
        } else {
            companies = companyRepository.findApprovedNearby(
                    request.getLatitude(), request.getLongitude(), radiusKm);
        }

        return companies.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id) {
        Company company = companyRepository.findByIdWithUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));
        return mapToResponse(company);
    }

    @Transactional(readOnly = true)
    public CompanyResponse getMyCompany() {
        Long userId = userService.getCurrentUserId();
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "userId", userId));
        return mapToResponse(company);
    }

    @Transactional
    public CompanyResponse updateMyCompany(UpdateCompanyRequest request) {
        Long userId = userService.getCurrentUserId();
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "userId", userId));

        boolean criticalChange = false;

        if (request.getCorporateName() != null) {
            company.setCorporateName(request.getCorporateName());
            criticalChange = true;
        }
        if (request.getTradeName() != null) {
            company.setTradeName(request.getTradeName());
        }
        if (request.getAddress() != null) {
            company.setAddress(request.getAddress());
            criticalChange = true;
        }
        if (request.getLatitude() != null && request.getLongitude() != null) {
            company.setLatitude(request.getLatitude());
            company.setLongitude(request.getLongitude());
            // Também atualizar o Point para compatibilidade com PostGIS
            GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
            Point location = geometryFactory.createPoint(new Coordinate(request.getLongitude(), request.getLatitude()));
            company.setLocation(location);
            criticalChange = true;
        }
        if (request.getServiceRadiusKm() != null) {
            company.setServiceRadiusKm(request.getServiceRadiusKm());
        }

        // Se houve mudança crítica, volta para PENDING_APPROVAL
        if (criticalChange && company.getStatus() == CompanyStatus.APPROVED) {
            company.setStatus(CompanyStatus.PENDING_APPROVAL);
            company.setRejectionReason(null);
        }

        // Atualizar licença ambiental se fornecida
        if (request.getLicenseNumber() != null || request.getLicenseExpiryDate() != null) {
            EnvironmentalLicense license = licenseRepository.findByCompanyId(company.getId())
                    .orElseGet(() -> EnvironmentalLicense.builder().company(company).build());

            if (request.getLicenseNumber() != null) license.setNumber(request.getLicenseNumber());
            if (request.getLicenseIssuingBody() != null) license.setIssuingBody(request.getLicenseIssuingBody());
            if (request.getLicenseIssueDate() != null) license.setIssueDate(LocalDate.parse(request.getLicenseIssueDate()));
            if (request.getLicenseExpiryDate() != null) license.setExpiryDate(LocalDate.parse(request.getLicenseExpiryDate()));
            if (request.getLicenseDocumentUrl() != null) license.setDocumentUrl(request.getLicenseDocumentUrl());

            // Recalcular status da licença
            license.setStatus(license.isValid() ? LicenseStatus.VALID : LicenseStatus.EXPIRED);
            licenseRepository.save(license);
        }

        // Atualizar categorias se fornecidas
        if (request.getCategoryIds() != null) {
            companyCategoryRepository.deleteByCompanyId(company.getId());
            for (Long categoryId : request.getCategoryIds()) {
                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
                CompanyCategory cc = CompanyCategory.builder()
                        .company(company)
                        .category(category)
                        .accepted(true)
                        .build();
                companyCategoryRepository.save(cc);
            }
        }

        companyRepository.save(company);
        return mapToResponse(company);
    }

    private CompanyResponse mapToResponse(Company company) {
        EnvironmentalLicense license = licenseRepository.findByCompanyId(company.getId()).orElse(null);
        List<CompanyCategory> companyCategories = companyCategoryRepository.findByCompanyId(company.getId());

        // Usar latitude/longitude diretos (funciona tanto H2 quanto PostGIS)
        Double latitude = company.getLatitude();
        Double longitude = company.getLongitude();
        if (latitude == null && company.getLocation() != null) {
            latitude = company.getLocation().getY();
            longitude = company.getLocation().getX();
        }

        return CompanyResponse.builder()
                .id(company.getId())
                .corporateName(company.getCorporateName())
                .cnpj(company.getCnpj())
                .tradeName(company.getTradeName())
                .address(company.getAddress())
                .latitude(latitude)
                .longitude(longitude)
                .serviceRadiusKm(company.getServiceRadiusKm())
                .status(company.getStatus())
                .rejectionReason(company.getRejectionReason())
                .createdAt(company.getCreatedAt())
                .categories(companyCategories.stream()
                        .map(cc -> CategoryResponse.builder()
                                .id(cc.getCategory().getId())
                                .code(cc.getCategory().getCode())
                                .name(cc.getCategory().getName())
                                .description(cc.getCategory().getDescription())
                                .iconUrl(cc.getCategory().getIconUrl())
                                .createdAt(cc.getCategory().getCreatedAt())
                                .build())
                        .toList())
                .license(license != null ? EnvironmentalLicenseResponse.builder()
                        .number(license.getNumber())
                        .issuingBody(license.getIssuingBody())
                        .issueDate(license.getIssueDate().toString())
                        .expiryDate(license.getExpiryDate().toString())
                        .status(license.getStatus().name())
                        .documentUrl(license.getDocumentUrl())
                        .build() : null)
                .build();
    }
}