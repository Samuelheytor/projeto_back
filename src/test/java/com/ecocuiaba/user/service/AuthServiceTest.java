package com.ecocuiaba.user.service;

import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.entity.CompanyCategory;
import com.ecocuiaba.company.entity.EnvironmentalLicense;
import com.ecocuiaba.company.repository.CompanyCategoryRepository;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.company.repository.EnvironmentalLicenseRepository;
import com.ecocuiaba.exception.BusinessRuleException;
import com.ecocuiaba.exception.ResourceNotFoundException;
import com.ecocuiaba.security.JwtService;
import com.ecocuiaba.shared.enums.CompanyStatus;
import com.ecocuiaba.shared.enums.LicenseStatus;
import com.ecocuiaba.user.dto.AuthResponse;
import com.ecocuiaba.user.dto.LoginRequest;
import com.ecocuiaba.user.dto.RegisterCitizenRequest;
import com.ecocuiaba.user.dto.RegisterCompanyRequest;
import com.ecocuiaba.user.entity.Role;
import com.ecocuiaba.user.entity.User;
import com.ecocuiaba.user.repository.RoleRepository;
import com.ecocuiaba.user.repository.UserRepository;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private EnvironmentalLicenseRepository licenseRepository;
    @Mock
    private CompanyCategoryRepository companyCategoryRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private Role citizenRole;
    private Role companyRole;
    private Category category;

    @BeforeEach
    void setUp() {
        citizenRole = Role.builder().id(1L).name("ROLE_CITIZEN").build();
        companyRole = Role.builder().id(2L).name("ROLE_COMPANY").build();

        category = Category.builder().id(1L).code("SMARTPHONE").name("Smartphones").build();
    }

    @Test
    void registerCitizen_shouldCreateUserWithCitizenRole() {
        RegisterCitizenRequest request = RegisterCitizenRequest.builder()
                .email("new@test.com")
                .password("password123")
                .fullName("New Citizen")
                .build();

        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_CITIZEN")).thenReturn(Optional.of(citizenRole));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh-token");

        AuthResponse response = authService.registerCitizen(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        verify(userRepository).save(argThat(u ->
                u.getEmail().equals("new@test.com") &&
                u.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_CITIZEN"))
        ));
    }

    @Test
    void registerCitizen_shouldThrowIfEmailExists() {
        RegisterCitizenRequest request = RegisterCitizenRequest.builder()
                .email("existing@test.com")
                .password("password123")
                .fullName("Test")
                .build();

        when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> authService.registerCitizen(request));
    }

    @Test
    void registerCompany_shouldCreateUserCompanyAndLicense() {
        RegisterCompanyRequest request = RegisterCompanyRequest.builder()
                .email("company@test.com")
                .password("password123")
                .fullName("Company Owner")
                .corporateName("Reciclagem LTDA")
                .cnpj("12.345.678/0001-90")
                .address("Rua A, 100")
                .latitude(-15.0)
                .longitude(-56.0)
                .serviceRadiusKm(BigDecimal.valueOf(15.0))
                .licenseNumber("LIC-001")
                .licenseIssuingBody("SEMA")
                .licenseIssueDate("2023-01-01")
                .licenseExpiryDate("2025-12-31")
                .categoryIds(List.of(1L))
                .build();

        when(userRepository.existsByEmail("company@test.com")).thenReturn(false);
        when(companyRepository.findByCnpj("12.345.678/0001-90")).thenReturn(Optional.empty());
        when(roleRepository.findByName("ROLE_COMPANY")).thenReturn(Optional.of(companyRole));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));
        when(licenseRepository.save(any(EnvironmentalLicense.class))).thenAnswer(inv -> inv.getArgument(0));
        when(companyCategoryRepository.save(any(CompanyCategory.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh-token");

        AuthResponse response = authService.registerCompany(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());

        // Verificar se empresa foi criada com status PENDING_APPROVAL
        verify(companyRepository).save(argThat(c ->
                c.getStatus() == CompanyStatus.PENDING_APPROVAL &&
                c.getCnpj().equals("12.345.678/0001-90")
        ));

        // Verificar se licença foi criada
        verify(licenseRepository).save(argThat(l ->
                l.getNumber().equals("LIC-001") &&
                l.getStatus() == LicenseStatus.VALID
        ));
    }

    @Test
    void registerCompany_shouldThrowIfCnpjExists() {
        RegisterCompanyRequest request = RegisterCompanyRequest.builder()
                .email("company@test.com")
                .password("password123")
                .fullName("Company Owner")
                .corporateName("Reciclagem LTDA")
                .cnpj("12.345.678/0001-90")
                .address("Rua A, 100")
                .latitude(-15.0)
                .longitude(-56.0)
                .serviceRadiusKm(BigDecimal.valueOf(15.0))
                .licenseNumber("LIC-001")
                .licenseIssuingBody("SEMA")
                .licenseIssueDate("2023-01-01")
                .licenseExpiryDate("2025-12-31")
                .build();

        when(userRepository.existsByEmail("company@test.com")).thenReturn(false);
        when(companyRepository.findByCnpj("12.345.678/0001-90")).thenReturn(Optional.of(Company.builder().build()));

        assertThrows(BusinessRuleException.class, () -> authService.registerCompany(request));
    }

    @Test
    void login_shouldAuthenticateAndReturnTokens() {
        LoginRequest request = LoginRequest.builder()
                .email("user@test.com")
                .password("password123")
                .build();

        User user = User.builder()
                .id(1L)
                .email("user@test.com")
                .passwordHash("encoded")
                .fullName("Test User")
                .roles(Set.of(citizenRole))
                .build();

        Authentication auth = new UsernamePasswordAuthenticationToken(
                new com.ecocuiaba.security.UserDetailsImpl(user), null, Set.of());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
    }
}