package com.ecocuiaba.collection.service;

import com.ecocuiaba.category.dto.CategoryResponse;
import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.collection.dto.CollectionOrderResponse;
import com.ecocuiaba.collection.dto.CreateCollectionOrderRequest;
import com.ecocuiaba.collection.dto.CompleteOrderRequest;
import com.ecocuiaba.collection.dto.RatingRequest;
import com.ecocuiaba.collection.dto.RatingResponse;
import com.ecocuiaba.collection.dto.StatusHistoryResponse;
import com.ecocuiaba.collection.entity.CollectionOrder;
import com.ecocuiaba.collection.entity.CollectionStatusHistory;
import com.ecocuiaba.collection.entity.Rating;
import com.ecocuiaba.collection.repository.CollectionOrderRepository;
import com.ecocuiaba.collection.repository.CollectionStatusHistoryRepository;
import com.ecocuiaba.collection.repository.RatingRepository;
import com.ecocuiaba.company.dto.CompanyResponse;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.exception.BusinessRuleException;
import com.ecocuiaba.exception.InvalidStatusTransitionException;
import com.ecocuiaba.exception.ResourceNotFoundException;
import com.ecocuiaba.shared.enums.CollectionStatus;
import com.ecocuiaba.user.dto.UserProfileResponse;
import com.ecocuiaba.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CollectionOrderService {

    private final CollectionOrderRepository orderRepository;
    private final CollectionStatusHistoryRepository historyRepository;
    private final RatingRepository ratingRepository;
    private final CategoryRepository categoryRepository;
    private final CompanyRepository companyRepository;
    private final UserService userService;

    @Transactional
    public CollectionOrderResponse createOrder(CreateCollectionOrderRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        // Buscar empresas elegíveis próximas (usando lat/lon diretos)
        List<Company> eligibleCompanies = companyRepository.findApprovedNearbyByCategory(
                request.getLatitude(), request.getLongitude(),
                50.0, // 50km default search radius for matching
                request.getCategoryId()
        );

        Company assignedCompany = null;
        if (!eligibleCompanies.isEmpty()) {
            // Atribuir à empresa mais próxima (simplificado - poderia ser round-robin, menor carga, etc.)
            assignedCompany = eligibleCompanies.get(0);
        }

        CollectionOrder order = CollectionOrder.builder()
                .citizen(userService.getCurrentUser())
                .company(assignedCompany)
                .category(category)
                .pickupLatitude(request.getLatitude())
                .pickupLongitude(request.getLongitude())
                .pickupAddress(request.getPickupAddress())
                .preferredDate(request.getPreferredDate() != null ? Instant.parse(request.getPreferredDate()) : null)
                .status(CollectionStatus.REQUESTED)
                .notes(request.getNotes())
                .build();

        orderRepository.save(order);

        // Registrar histórico inicial
        recordStatusChange(order, null, CollectionStatus.REQUESTED, userService.getCurrentUser(), "Order created");

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<CollectionOrderResponse> getMyOrders(CollectionStatus status) {
        Long userId = userService.getCurrentUserId();
        List<CollectionOrder> orders;
        if (status != null) {
            orders = orderRepository.findByCitizenIdAndStatus(userId, status, org.springframework.data.domain.Pageable.unpaged()).getContent();
        } else {
            orders = orderRepository.findByCitizenId(userId, org.springframework.data.domain.Pageable.unpaged()).getContent();
        }
        return orders.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public CollectionOrderResponse getOrderById(Long id) {
        CollectionOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("CollectionOrder", "id", id));

        // Verificar permissão: cidadão dono ou empresa atribuída
        Long currentUserId = userService.getCurrentUserId();
        boolean isCitizen = order.getCitizen().getId().equals(currentUserId);
        boolean isCompany = order.getCompany() != null && order.getCompany().getUser().getId().equals(currentUserId);

        if (!isCitizen && !isCompany) {
            throw new BusinessRuleException("Access denied to this order");
        }

        return mapToResponse(order);
    }

    @Transactional
    public CollectionOrderResponse cancelOrder(Long id) {
        CollectionOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("CollectionOrder", "id", id));

        if (!order.getCitizen().getId().equals(userService.getCurrentUserId())) {
            throw new BusinessRuleException("Only the citizen who created the order can cancel it");
        }

        validateTransition(order.getStatus(), CollectionStatus.CANCELLED);
        CollectionStatus fromStatus = order.getStatus();
        order.setStatus(CollectionStatus.CANCELLED);
        orderRepository.save(order);

        recordStatusChange(order, fromStatus, CollectionStatus.CANCELLED, userService.getCurrentUser(), "Cancelled by citizen");
        return mapToResponse(order);
    }

    // Métodos para empresa
    @Transactional(readOnly = true)
    public List<CollectionOrderResponse> getMyCompanyOrders(CollectionStatus status) {
        Long userId = userService.getCurrentUserId();
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "userId", userId));

        List<CollectionOrder> orders;
        if (status != null) {
            orders = orderRepository.findByCompanyIdAndStatus(company.getId(), status, org.springframework.data.domain.Pageable.unpaged()).getContent();
        } else {
            orders = orderRepository.findByCompanyId(company.getId());
        }
        return orders.stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public CollectionOrderResponse acceptOrder(Long id) {
        CollectionOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("CollectionOrder", "id", id));

        validateCompanyAccess(order);
        validateTransition(order.getStatus(), CollectionStatus.ACCEPTED);

        CollectionStatus fromStatus = order.getStatus();
        order.setStatus(CollectionStatus.ACCEPTED);
        orderRepository.save(order);

        recordStatusChange(order, fromStatus, CollectionStatus.ACCEPTED, userService.getCurrentUser(), "Accepted by company");
        return mapToResponse(order);
    }

    @Transactional
    public CollectionOrderResponse rejectOrder(Long id) {
        CollectionOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("CollectionOrder", "id", id));

        validateCompanyAccess(order);
        validateTransition(order.getStatus(), CollectionStatus.CANCELLED); // Rejeição = cancelamento

        CollectionStatus fromStatus = order.getStatus();
        order.setStatus(CollectionStatus.CANCELLED);
        orderRepository.save(order);

        recordStatusChange(order, fromStatus, CollectionStatus.CANCELLED, userService.getCurrentUser(), "Rejected by company");
        return mapToResponse(order);
    }

    @Transactional
    public CollectionOrderResponse startOrder(Long id) {
        CollectionOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("CollectionOrder", "id", id));

        validateCompanyAccess(order);
        validateTransition(order.getStatus(), CollectionStatus.IN_PROGRESS);

        CollectionStatus fromStatus = order.getStatus();
        order.setStatus(CollectionStatus.IN_PROGRESS);
        orderRepository.save(order);

        recordStatusChange(order, fromStatus, CollectionStatus.IN_PROGRESS, userService.getCurrentUser(), "Collection started");
        return mapToResponse(order);
    }

    @Transactional
    public CollectionOrderResponse completeOrder(Long id, CompleteOrderRequest request) {
        CollectionOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("CollectionOrder", "id", id));

        validateCompanyAccess(order);
        validateTransition(order.getStatus(), CollectionStatus.COMPLETED);

        CollectionStatus fromStatus = order.getStatus();
        order.setStatus(CollectionStatus.COMPLETED);
        order.setWeightKg(request.getWeightKg());
        order.setQuantity(request.getQuantity());
        orderRepository.save(order);

        recordStatusChange(order, fromStatus, CollectionStatus.COMPLETED, userService.getCurrentUser(), "Collection completed");
        return mapToResponse(order);
    }

    @Transactional
    public CollectionOrderResponse rateOrder(Long id, RatingRequest request) {
        CollectionOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("CollectionOrder", "id", id));

        if (!order.getCitizen().getId().equals(userService.getCurrentUserId())) {
            throw new BusinessRuleException("Only the citizen who created the order can rate it");
        }

        if (order.getStatus() != CollectionStatus.COMPLETED) {
            throw new BusinessRuleException("Can only rate completed orders");
        }

        if (ratingRepository.findByOrderId(id).isPresent()) {
            throw new BusinessRuleException("Order already rated");
        }

        Rating rating = Rating.builder()
                .order(order)
                .citizen(userService.getCurrentUser())
                .score(request.getScore())
                .comment(request.getComment())
                .build();

        ratingRepository.save(rating);
        return mapToResponse(order);
    }

    private void validateCompanyAccess(CollectionOrder order) {
        Long userId = userService.getCurrentUserId();
        if (order.getCompany() == null || !order.getCompany().getUser().getId().equals(userId)) {
            throw new BusinessRuleException("Access denied: order not assigned to your company");
        }
    }

    private void validateTransition(CollectionStatus from, CollectionStatus to) {
        Set<CollectionStatus> validTransitions = getValidTransitions(from);
        if (!validTransitions.contains(to)) {
            throw new InvalidStatusTransitionException(from.name(), to.name());
        }
    }

    private Set<CollectionStatus> getValidTransitions(CollectionStatus from) {
        return switch (from) {
            case REQUESTED -> Set.of(CollectionStatus.ACCEPTED, CollectionStatus.CANCELLED);
            case ACCEPTED -> Set.of(CollectionStatus.IN_PROGRESS, CollectionStatus.CANCELLED);
            case IN_PROGRESS -> Set.of(CollectionStatus.COMPLETED, CollectionStatus.CANCELLED);
            case COMPLETED, CANCELLED -> Set.of(); // Estados terminais
        };
    }

    private void recordStatusChange(CollectionOrder order, CollectionStatus from, CollectionStatus to, com.ecocuiaba.user.entity.User changedBy, String note) {
        CollectionStatusHistory history = CollectionStatusHistory.builder()
                .order(order)
                .fromStatus(from)
                .toStatus(to)
                .changedBy(changedBy)
                .note(note)
                .build();
        historyRepository.save(history);
    }

    private CollectionOrderResponse mapToResponse(CollectionOrder order) {
        List<CollectionStatusHistory> history = historyRepository.findByOrderIdOrderByChangedAtAsc(order.getId());
        Rating rating = ratingRepository.findByOrderId(order.getId()).orElse(null);

        // Usar latitude/longitude diretos (funciona tanto H2 quanto PostGIS)
        Double pickupLat = order.getPickupLatitude();
        Double pickupLon = order.getPickupLongitude();
        if (pickupLat == null && order.getPickupLocation() != null) {
            pickupLat = order.getPickupLocation().getY();
            pickupLon = order.getPickupLocation().getX();
        }

        Double companyLat = null;
        Double companyLon = null;
        if (order.getCompany() != null) {
            companyLat = order.getCompany().getLatitude();
            companyLon = order.getCompany().getLongitude();
            if (companyLat == null && order.getCompany().getLocation() != null) {
                companyLat = order.getCompany().getLocation().getY();
                companyLon = order.getCompany().getLocation().getX();
            }
        }

        return CollectionOrderResponse.builder()
                .id(order.getId())
                .citizen(order.getCitizen() != null ? UserProfileResponse.builder()
                        .id(order.getCitizen().getId())
                        .email(order.getCitizen().getEmail())
                        .fullName(order.getCitizen().getFullName())
                        .phone(order.getCitizen().getPhone())
                        .enabled(order.getCitizen().isEnabled())
                        .createdAt(order.getCitizen().getCreatedAt())
                        .roles(order.getCitizen().getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet()))
                        .build() : null)
                .company(order.getCompany() != null ? CompanyResponse.builder()
                        .id(order.getCompany().getId())
                        .corporateName(order.getCompany().getCorporateName())
                        .cnpj(order.getCompany().getCnpj())
                        .tradeName(order.getCompany().getTradeName())
                        .address(order.getCompany().getAddress())
                        .latitude(companyLat)
                        .longitude(companyLon)
                        .serviceRadiusKm(order.getCompany().getServiceRadiusKm())
                        .status(order.getCompany().getStatus())
                        .rejectionReason(order.getCompany().getRejectionReason())
                        .createdAt(order.getCompany().getCreatedAt())
                        .build() : null)
                .category(order.getCategory() != null ? CategoryResponse.builder()
                        .id(order.getCategory().getId())
                        .code(order.getCategory().getCode())
                        .name(order.getCategory().getName())
                        .description(order.getCategory().getDescription())
                        .iconUrl(order.getCategory().getIconUrl())
                        .createdAt(order.getCategory().getCreatedAt())
                        .build() : null)
                .latitude(pickupLat)
                .longitude(pickupLon)
                .pickupAddress(order.getPickupAddress())
                .preferredDate(order.getPreferredDate())
                .status(order.getStatus())
                .weightKg(order.getWeightKg())
                .quantity(order.getQuantity())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .statusHistory(history.stream().map(h -> StatusHistoryResponse.builder()
                        .id(h.getId())
                        .fromStatus(h.getFromStatus())
                        .toStatus(h.getToStatus())
                        .changedBy(h.getChangedBy().getFullName())
                        .note(h.getNote())
                        .changedAt(h.getChangedAt())
                        .build()).toList())
                .rating(rating != null ? RatingResponse.builder()
                        .id(rating.getId())
                        .score(rating.getScore())
                        .comment(rating.getComment())
                        .createdAt(rating.getCreatedAt())
                        .build() : null)
                .build();
    }
}