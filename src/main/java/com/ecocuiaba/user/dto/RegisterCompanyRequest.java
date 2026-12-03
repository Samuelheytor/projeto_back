package com.ecocuiaba.user.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterCompanyRequest {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 100)
    private String password;

    @NotBlank
    @Size(max = 255)
    private String fullName;

    @Size(max = 20)
    private String phone;

    // Dados da empresa
    @NotBlank
    @Size(max = 255)
    private String corporateName;

    @NotBlank
    @Size(min = 14, max = 18)
    private String cnpj;

    @Size(max = 255)
    private String tradeName;

    @NotBlank
    private String address;

    @NotNull
    @DecimalMin("-90.0") @DecimalMax("90.0")
    private Double latitude;

    @NotNull
    @DecimalMin("-180.0") @DecimalMax("180.0")
    private Double longitude;

    @NotNull
    @DecimalMin(value = "0.1", message = "Service radius must be greater than 0")
    @DecimalMax(value = "500.0", message = "Service radius cannot exceed 500 km")
    private BigDecimal serviceRadiusKm;

    // Licença ambiental
    @NotBlank
    private String licenseNumber;

    @NotBlank
    private String licenseIssuingBody;

    @NotNull
    private String licenseIssueDate; // ISO format: yyyy-MM-dd

    @NotNull
    private String licenseExpiryDate; // ISO format: yyyy-MM-dd

    private String licenseDocumentUrl;

    // Categorias aceitas
    private java.util.List<Long> categoryIds;
}