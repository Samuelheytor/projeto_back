package com.ecocuiaba.collection.controller;

import com.ecocuiaba.collection.dto.CollectionOrderResponse;
import com.ecocuiaba.collection.dto.CompleteOrderRequest;
import com.ecocuiaba.collection.dto.CreateCollectionOrderRequest;
import com.ecocuiaba.collection.dto.RatingRequest;
import com.ecocuiaba.collection.service.CollectionOrderService;
import com.ecocuiaba.shared.dto.ApiResponse;
import com.ecocuiaba.shared.enums.CollectionStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/collection-orders")
@RequiredArgsConstructor
public class CollectionOrderController {

    private final CollectionOrderService collectionOrderService;

    // Cidadão
    @PostMapping
    @PreAuthorize("hasRole('ROLE_CITIZEN')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> createOrder(@Valid @RequestBody CreateCollectionOrderRequest request) {
        CollectionOrderResponse order = collectionOrderService.createOrder(request);
        return ResponseEntity.ok(ApiResponse.success(order, "Collection order created successfully"));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('ROLE_CITIZEN')")
    public ResponseEntity<ApiResponse<List<CollectionOrderResponse>>> getMyOrders(
            @RequestParam(required = false) CollectionStatus status) {
        List<CollectionOrderResponse> orders = collectionOrderService.getMyOrders(status);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_CITIZEN') or hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> getOrderById(@PathVariable Long id) {
        CollectionOrderResponse order = collectionOrderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ROLE_CITIZEN')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> cancelOrder(@PathVariable Long id) {
        CollectionOrderResponse order = collectionOrderService.cancelOrder(id);
        return ResponseEntity.ok(ApiResponse.success(order, "Order cancelled successfully"));
    }

    @PostMapping("/{id}/rating")
    @PreAuthorize("hasRole('ROLE_CITIZEN')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> rateOrder(
            @PathVariable Long id,
            @Valid @RequestBody RatingRequest request) {
        CollectionOrderResponse order = collectionOrderService.rateOrder(id, request);
        return ResponseEntity.ok(ApiResponse.success(order, "Rating submitted successfully"));
    }

    // Empresa
    @GetMapping("/company/me")
    @PreAuthorize("hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<List<CollectionOrderResponse>>> getMyCompanyOrders(
            @RequestParam(required = false) CollectionStatus status) {
        List<CollectionOrderResponse> orders = collectionOrderService.getMyCompanyOrders(status);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @PutMapping("/{id}/accept")
    @PreAuthorize("hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> acceptOrder(@PathVariable Long id) {
        CollectionOrderResponse order = collectionOrderService.acceptOrder(id);
        return ResponseEntity.ok(ApiResponse.success(order, "Order accepted"));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> rejectOrder(@PathVariable Long id) {
        CollectionOrderResponse order = collectionOrderService.rejectOrder(id);
        return ResponseEntity.ok(ApiResponse.success(order, "Order rejected"));
    }

    @PutMapping("/{id}/start")
    @PreAuthorize("hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> startOrder(@PathVariable Long id) {
        CollectionOrderResponse order = collectionOrderService.startOrder(id);
        return ResponseEntity.ok(ApiResponse.success(order, "Collection started"));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<CollectionOrderResponse>> completeOrder(
            @PathVariable Long id,
            @Valid @RequestBody CompleteOrderRequest request) {
        CollectionOrderResponse order = collectionOrderService.completeOrder(id, request);
        return ResponseEntity.ok(ApiResponse.success(order, "Collection completed successfully"));
    }
}