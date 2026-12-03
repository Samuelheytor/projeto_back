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
import com.ecocuiaba.security.UserDetailsImpl;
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
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CompanyRepository companyRepository;
    private final EnvironmentalLicenseRepository licenseRepository;
    private final CompanyCategoryRepository companyCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse registerCitizen(RegisterCitizenRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Email already registered");
        }

        Role citizenRole = roleRepository.findByName("ROLE_CITIZEN")
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", "ROLE_CITIZEN"));

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .enabled(true)
                .roles(new HashSet<>(Set.of(citizenRole)))
                .build();

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse registerCompany(RegisterCompanyRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Email already registered");
        }
        if (LocalDate.parse(request.getLicenseExpiryDate()).isBefore(LocalDate.parse(request.getLicenseIssueDate()))) {
            throw new BusinessRuleException("License expiry must not precede issue date");
        }
        if (companyRepository.findByCnpj(request.getCnpj()).isPresent()) {
            throw new BusinessRuleException("CNPJ already registered");
        }

        Role companyRole = roleRepository.findByName("ROLE_COMPANY")
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", "ROLE_COMPANY"));

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .enabled(true)
                .roles(new HashSet<>(Set.of(companyRole)))
                .build();

        userRepository.save(user);

        // Criar empresa com status PENDING_APPROVAL
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        Point location = geometryFactory.createPoint(new Coordinate(request.getLongitude(), request.getLatitude()));

        Company company = Company.builder()
                .user(user)
                .corporateName(request.getCorporateName())
                .cnpj(request.getCnpj())
                .tradeName(request.getTradeName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .location(location)
                .serviceRadiusKm(request.getServiceRadiusKm())
                .status(CompanyStatus.PENDING_APPROVAL)
                .build();

        companyRepository.save(company);

        // Licença ambiental
        EnvironmentalLicense license = EnvironmentalLicense.builder()
                .company(company)
                .number(request.getLicenseNumber())
                .issuingBody(request.getLicenseIssuingBody())
                .issueDate(LocalDate.parse(request.getLicenseIssueDate()))
                .expiryDate(LocalDate.parse(request.getLicenseExpiryDate()))
                .status(LicenseStatus.VALID)
                .documentUrl(request.getLicenseDocumentUrl())
                .build();

        licenseRepository.save(license);

        // Categorias
        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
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

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return buildAuthResponse(userDetails);
    }

    private AuthResponse buildAuthResponse(User user) {
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        return buildAuthResponse(userDetails);
    }

    private AuthResponse buildAuthResponse(UserDetailsImpl userDetails) {
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(userDetails.getId())
                .email(userDetails.getUsername())
                .fullName(userDetails.getFullName())
                .roles(userDetails.getAuthorities().stream().map(a -> a.getAuthority()).collect(java.util.stream.Collectors.toSet()))
                .build();
    }
}