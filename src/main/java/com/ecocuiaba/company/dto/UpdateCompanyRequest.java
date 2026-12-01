package com.ecocuiaba.company.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class UpdateCompanyRequest {

    @Size(max = 255)
    private String corporateName;

    @Size(max = 255)
    private String tradeName;

    private String address;

    private Double latitude;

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