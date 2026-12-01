package com.ecocuiaba.company.dto;

import com.ecocuiaba.category.dto.CategoryResponse;
import com.ecocuiaba.shared.enums.CompanyStatus;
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
public class CompanyResponse {
    private Long id;
    private String corporateName;
    private String cnpj;
    private String tradeName;
    private String address;
    private Double latitude;
    private Double longitude;
    private BigDecimal serviceRadiusKm;
    private CompanyStatus status;
    private String rejectionReason;
    private Instant createdAt;
    private List<CategoryResponse> categories;
    private EnvironmentalLicenseResponse license;
}