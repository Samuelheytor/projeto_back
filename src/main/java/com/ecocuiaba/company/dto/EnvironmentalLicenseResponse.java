package com.ecocuiaba.company.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnvironmentalLicenseResponse {
    private String number;
    private String issuingBody;
    private String issueDate;
    private String expiryDate;
    private String status;
    private String documentUrl;
}