package com.ecocuiaba.company.controller;

import com.ecocuiaba.company.dto.CompanyResponse;
import com.ecocuiaba.company.dto.NearbyCompanyRequest;
import com.ecocuiaba.company.dto.UpdateCompanyRequest;
import com.ecocuiaba.company.service.CompanyService;
import com.ecocuiaba.shared.dto.ApiResponse;
import com.ecocuiaba.shared.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> findNearby(@Valid NearbyCompanyRequest request) {
        List<CompanyResponse> companies = companyService.findNearby(request);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyById(@PathVariable Long id) {
        CompanyResponse company = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.success(company));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<CompanyResponse>> getMyCompany() {
        CompanyResponse company = companyService.getMyCompany();
        return ResponseEntity.ok(ApiResponse.success(company));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('ROLE_COMPANY')")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateMyCompany(@Valid @RequestBody UpdateCompanyRequest request) {
        CompanyResponse company = companyService.updateMyCompany(request);
        return ResponseEntity.ok(ApiResponse.success(company, "Company updated successfully"));
    }
}