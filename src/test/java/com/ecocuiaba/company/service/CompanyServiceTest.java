package com.ecocuiaba.company.service;

import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.company.dto.NearbyCompanyRequest;
import com.ecocuiaba.company.dto.UpdateCompanyRequest;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.entity.CompanyCategory;
import com.ecocuiaba.company.entity.EnvironmentalLicense;
import com.ecocuiaba.company.repository.CompanyCategoryRepository;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.company.repository.EnvironmentalLicenseRepository;
import com.ecocuiaba.exception.ResourceNotFoundException;
import com.ecocuiaba.shared.enums.CompanyStatus;
import com.ecocuiaba.shared.enums.LicenseStatus;
import com.ecocuiaba.user.entity.Role;
import com.ecocuiaba.user.entity.User;
import com.ecocuiaba.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private EnvironmentalLicenseRepository licenseRepository;
    @Mock
    private CompanyCategoryRepository companyCategoryRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserService userService;

    @InjectMocks
    private CompanyService companyService;

    private User companyUser;
    private Company company;
    private Category category;
    private Point location;

    @BeforeEach
    void setUp() {
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        location = geometryFactory.createPoint(new Coordinate(-56.0, -15.0));

        Role companyRole = Role.builder().id(2L).name("ROLE_COMPANY").build();

        companyUser = User.builder()
                .id(2L)
                .email("company@test.com")
                .fullName("Test Company")
                .roles(Set.of(companyRole))
                .build();

        company = Company.builder()
                .id(1L)
                .user(companyUser)
                .corporateName("Test Reciclagem LTDA")
                .cnpj("12.345.678/0001-90")
                .address("Av. Principal, 100")
                .location(location)
                .serviceRadiusKm(BigDecimal.valueOf(10.0))
                .status(CompanyStatus.APPROVED)
                .build();

        EnvironmentalLicense license = EnvironmentalLicense.builder()
                .id(1L)
                .company(company)
                .number("LIC-123")
                .issuingBody("SEMA-MT")
                .issueDate(LocalDate.now().minusYears(1))
                .expiryDate(LocalDate.now().plusYears(1))
                .status(LicenseStatus.VALID)
                .build();
        company.setEnvironmentalLicense(license);

        category = Category.builder()
                .id(1L)
                .code("SMARTPHONE")
                .name("Smartphones")
                .build();
    }

    @Test
    void findNearby_shouldReturnApprovedCompaniesWithinRadius() {
        NearbyCompanyRequest request = NearbyCompanyRequest.builder()
                .latitude(-15.0)
                .longitude(-56.0)
                .radiusKm(20.0)
                .build();

        when(companyRepository.findApprovedNearby(anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(Collections.singletonList(company));

        var result = companyService.findNearby(request);

        assertEquals(1, result.size());
        assertEquals(company.getId(), result.get(0).getId());
        verify(companyRepository).findApprovedNearby(anyDouble(), anyDouble(), anyDouble());
    }

    @Test
    void findNearby_withCategory_shouldFilterByCategory() {
        NearbyCompanyRequest request = NearbyCompanyRequest.builder()
                .latitude(-15.0)
                .longitude(-56.0)
                .radiusKm(20.0)
                .categoryId(1L)
                .build();

        when(companyRepository.findApprovedNearbyByCategory(anyDouble(), anyDouble(), anyDouble(), anyLong()))
                .thenReturn(Collections.singletonList(company));

        var result = companyService.findNearby(request);

        assertEquals(1, result.size());
        verify(companyRepository).findApprovedNearbyByCategory(anyDouble(), anyDouble(), anyDouble(), anyLong());
    }

    @Test
    void updateMyCompany_shouldUpdateBasicFields() {
        UpdateCompanyRequest request = UpdateCompanyRequest.builder()
                .tradeName("Novo Nome Fantasia")
                .serviceRadiusKm(BigDecimal.valueOf(25.0))
                .build();

        when(userService.getCurrentUserId()).thenReturn(2L);
        when(companyRepository.findByUserId(2L)).thenReturn(Optional.of(company));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = companyService.updateMyCompany(request);

        assertEquals("Novo Nome Fantasia", result.getTradeName());
        assertEquals(BigDecimal.valueOf(25.0), result.getServiceRadiusKm());
        // Status deve permanecer APPROVED (mudança não-crítica)
        assertEquals(CompanyStatus.APPROVED, result.getStatus());
    }

    @Test
    void updateMyCompany_withCriticalChange_shouldSetPendingApproval() {
        UpdateCompanyRequest request = UpdateCompanyRequest.builder()
                .address("Nova Rua, 456")
                .latitude(-15.1)
                .longitude(-56.1)
                .build();

        when(userService.getCurrentUserId()).thenReturn(2L);
        when(companyRepository.findByUserId(2L)).thenReturn(Optional.of(company));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = companyService.updateMyCompany(request);

        assertEquals("Nova Rua, 456", result.getAddress());
        // Mudança crítica (endereço + localização) deve voltar para PENDING_APPROVAL
        assertEquals(CompanyStatus.PENDING_APPROVAL, result.getStatus());
    }

    @Test
    void updateMyCompany_shouldUpdateLicenseAndRecalculateStatus() {
        UpdateCompanyRequest request = UpdateCompanyRequest.builder()
                .licenseExpiryDate(LocalDate.now().minusDays(1).toString()) // Vencida
                .build();

        EnvironmentalLicense license = EnvironmentalLicense.builder()
                .id(1L)
                .company(company)
                .number("LIC-123")
                .issuingBody("SEMA-MT")
                .issueDate(LocalDate.now().minusYears(1))
                .expiryDate(LocalDate.now().plusYears(1))
                .status(LicenseStatus.VALID)
                .build();

        when(userService.getCurrentUserId()).thenReturn(2L);
        when(companyRepository.findByUserId(2L)).thenReturn(Optional.of(company));
        when(licenseRepository.findByCompanyId(1L)).thenReturn(Optional.of(license));
        when(licenseRepository.save(any(EnvironmentalLicense.class))).thenAnswer(inv -> inv.getArgument(0));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = companyService.updateMyCompany(request);

        // Licença deve ficar EXPIRED
        assertNotNull(result.getLicense());
        assertEquals("EXPIRED", result.getLicense().getStatus());
    }

    @Test
    void getMyCompany_shouldThrowIfNotFound() {
        when(userService.getCurrentUserId()).thenReturn(999L);
        when(companyRepository.findByUserId(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> companyService.getMyCompany());
    }
}