package com.ecocuiaba.collection.dto;

import com.ecocuiaba.category.dto.CategoryResponse;
import com.ecocuiaba.company.dto.CompanyResponse;
import com.ecocuiaba.shared.enums.CollectionStatus;
import com.ecocuiaba.user.dto.UserProfileResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectionOrderResponse {
    private Long id;
    private UserProfileResponse citizen;
    private CompanyResponse company;
    private CategoryResponse category;
    private Double latitude;
    private Double longitude;
    private String pickupAddress;
    private Instant preferredDate;
    private CollectionStatus status;
    private BigDecimal weightKg;
    private Integer quantity;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;
    private List<StatusHistoryResponse> statusHistory;
    private RatingResponse rating;
}