package com.ecocuiaba.company.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCompanyRequest {

    @Size(max = 255)
    private String corporateName;

    @Size(max = 255)
    private String tradeName;

    private String address;

    @DecimalMin("-90.0") @DecimalMax("90.0")
    private Double latitude;

    @DecimalMin("-180.0") @DecimalMax("180.0")
    private Double longitude;

    @DecimalMin(value = "0.1", message = "Service radius must be greater than 0")
    @DecimalMax(value = "500.0", message = "Service radius cannot exceed 500 km")
    private BigDecimal serviceRadiusKm;

    private String licenseNumber;

    private String licenseIssuingBody;

    private String licenseIssueDate;

    private String licenseExpiryDate;

    private String licenseDocumentUrl;

    private List<Long> categoryIds;
}