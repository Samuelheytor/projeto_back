package com.ecocuiaba.collection.service;

import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.collection.dto.CompleteOrderRequest;
import com.ecocuiaba.collection.dto.CreateCollectionOrderRequest;
import com.ecocuiaba.collection.dto.RatingRequest;
import com.ecocuiaba.collection.entity.CollectionOrder;
import com.ecocuiaba.collection.entity.Rating;
import com.ecocuiaba.collection.repository.CollectionOrderRepository;
import com.ecocuiaba.collection.repository.CollectionStatusHistoryRepository;
import com.ecocuiaba.collection.repository.RatingRepository;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.entity.EnvironmentalLicense;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.exception.BusinessRuleException;
import com.ecocuiaba.exception.InvalidStatusTransitionException;
import com.ecocuiaba.shared.enums.CollectionStatus;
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
class CollectionOrderServiceTest {

    @Mock
    private CollectionOrderRepository orderRepository;
    @Mock
    private CollectionStatusHistoryRepository historyRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private RatingRepository ratingRepository;
    @Mock
    private UserService userService;

    @InjectMocks
    private CollectionOrderService collectionOrderService;

    private User citizen;
    private User companyUser;
    private Company company;
    private Category category;
    private Point pickupLocation;

    @BeforeEach
    void setUp() {
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        pickupLocation = geometryFactory.createPoint(new Coordinate(-56.0, -15.0));

        Role citizenRole = Role.builder().id(1L).name("ROLE_CITIZEN").build();
        Role companyRole = Role.builder().id(2L).name("ROLE_COMPANY").build();

        citizen = User.builder()
                .id(1L)
                .email("citizen@test.com")
                .fullName("Test Citizen")
                .roles(Set.of(citizenRole))
                .build();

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
                .status(CompanyStatus.APPROVED)
                .location(pickupLocation)
                .serviceRadiusKm(BigDecimal.valueOf(10.0))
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
    void createOrder_shouldCreateOrderWithRequestedStatus() {
        CreateCollectionOrderRequest request = CreateCollectionOrderRequest.builder()
                .categoryId(1L)
                .latitude(-15.0)
                .longitude(-56.0)
                .pickupAddress("Rua Teste, 123")
                .build();

        when(userService.getCurrentUser()).thenReturn(citizen);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(companyRepository.findApprovedNearbyByCategory(anyDouble(), anyDouble(), anyDouble(), anyLong()))
                .thenReturn(Collections.singletonList(company));
        when(orderRepository.save(any(CollectionOrder.class))).thenAnswer(inv -> inv.getArgument(0));
        when(historyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = collectionOrderService.createOrder(request);

        assertNotNull(response);
        assertEquals(CollectionStatus.REQUESTED, response.getStatus());
        assertEquals(category.getId(), response.getCategory().getId());
        verify(orderRepository).save(any(CollectionOrder.class));
    }

    @Test
    void acceptOrder_shouldTransitionFromRequestedToAccepted() {
        CollectionOrder order = CollectionOrder.builder()
                .id(1L)
                .citizen(citizen)
                .company(company)
                .category(category)
                .pickupLocation(pickupLocation)
                .pickupAddress("Rua Teste, 123")
                .status(CollectionStatus.REQUESTED)
                .build();

        when(userService.getCurrentUser()).thenReturn(companyUser);
        when(userService.getCurrentUserId()).thenReturn(2L);
        when(orderRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CollectionOrder.class))).thenAnswer(inv -> inv.getArgument(0));
        when(historyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = collectionOrderService.acceptOrder(1L);

        assertEquals(CollectionStatus.ACCEPTED, response.getStatus());
    }

    @Test
    void acceptOrder_fromInvalidStatus_shouldThrowException() {
        CollectionOrder order = CollectionOrder.builder()
                .id(1L)
                .citizen(citizen)
                .company(company)
                .category(category)
                .pickupLocation(pickupLocation)
                .pickupAddress("Rua Teste, 123")
                .status(CollectionStatus.COMPLETED) // Estado terminal
                .build();

        when(userService.getCurrentUserId()).thenReturn(2L);
        when(orderRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(order));

        assertThrows(InvalidStatusTransitionException.class, () -> collectionOrderService.acceptOrder(1L));
    }

    @Test
    void completeOrder_shouldSetWeightAndQuantity() {
        CollectionOrder order = CollectionOrder.builder()
                .id(1L)
                .citizen(citizen)
                .company(company)
                .category(category)
                .pickupLocation(pickupLocation)
                .pickupAddress("Rua Teste, 123")
                .status(CollectionStatus.IN_PROGRESS)
                .build();

        CompleteOrderRequest request = CompleteOrderRequest.builder()
                .weightKg(BigDecimal.valueOf(5.5))
                .quantity(10)
                .build();

        when(userService.getCurrentUser()).thenReturn(companyUser);
        when(userService.getCurrentUserId()).thenReturn(2L);
        when(orderRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CollectionOrder.class))).thenAnswer(inv -> inv.getArgument(0));
        when(historyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = collectionOrderService.completeOrder(1L, request);

        assertEquals(CollectionStatus.COMPLETED, response.getStatus());
        assertEquals(BigDecimal.valueOf(5.5), response.getWeightKg());
        assertEquals(10, response.getQuantity());
    }

    @Test
    void rateOrder_shouldOnlyAllowCitizenToRateCompletedOrder() {
        CollectionOrder order = CollectionOrder.builder()
                .id(1L)
                .citizen(citizen)
                .company(company)
                .category(category)
                .pickupLocation(pickupLocation)
                .pickupAddress("Rua Teste, 123")
                .status(CollectionStatus.COMPLETED)
                .build();

        RatingRequest request = RatingRequest.builder()
                .score((short) 5)
                .comment("Excelente serviço")
                .build();

        Rating savedRating = Rating.builder()
                .order(order)
                .citizen(citizen)
                .score((short) 5)
                .comment("Excelente serviço")
                .build();

        when(userService.getCurrentUser()).thenReturn(citizen);
        when(userService.getCurrentUserId()).thenReturn(1L);
        when(orderRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(order));
        when(ratingRepository.findByOrderId(1L)).thenReturn(Optional.empty(), Optional.of(savedRating));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(inv -> inv.getArgument(0));
        when(historyRepository.findByOrderIdOrderByChangedAtAsc(1L)).thenReturn(Collections.emptyList());

        var response = collectionOrderService.rateOrder(1L, request);

        assertNotNull(response.getRating());
        assertEquals((short) 5, response.getRating().getScore());
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    void rateOrder_shouldRejectIfNotCompleted() {
        CollectionOrder order = CollectionOrder.builder()
                .id(1L)
                .citizen(citizen)
                .company(company)
                .category(category)
                .pickupLocation(pickupLocation)
                .pickupAddress("Rua Teste, 123")
                .status(CollectionStatus.ACCEPTED) // Não COMPLETED
                .build();

        RatingRequest request = RatingRequest.builder()
                .score((short) 5)
                .build();

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(orderRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(order));

        assertThrows(BusinessRuleException.class, () -> collectionOrderService.rateOrder(1L, request));
    }

    @Test
    void cancelOrder_shouldOnlyAllowCitizen() {
        CollectionOrder order = CollectionOrder.builder()
                .id(1L)
                .citizen(citizen)
                .company(company)
                .category(category)
                .pickupLocation(pickupLocation)
                .pickupAddress("Rua Teste, 123")
                .status(CollectionStatus.REQUESTED)
                .build();

        when(userService.getCurrentUserId()).thenReturn(2L); // company user trying to cancel
        when(orderRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(order));

        assertThrows(BusinessRuleException.class, () -> collectionOrderService.cancelOrder(1L));
    }
}