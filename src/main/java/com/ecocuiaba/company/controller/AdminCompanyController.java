package com.ecocuiaba.company.controller;

import com.ecocuiaba.company.dto.CompanyResponse;
import com.ecocuiaba.company.service.AdminCompanyService;
import com.ecocuiaba.shared.dto.ApiResponse;
import com.ecocuiaba.shared.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/companies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminCompanyController {

    private final AdminCompanyService adminCompanyService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CompanyResponse>>> getAllCompanies(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<CompanyResponse> result = adminCompanyService.getAllCompanies(
                status != null ? com.ecocuiaba.shared.enums.CompanyStatus.valueOf(status) : null,
                pageable
        );

        PageResponse<CompanyResponse> response = PageResponse.<CompanyResponse>builder()
                .content(result.getContent())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .first(result.isFirst())
                .last(result.isLast())
                .empty(result.isEmpty())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<CompanyResponse>> approveCompany(@PathVariable Long id) {
        CompanyResponse company = adminCompanyService.approveCompany(id);
        return ResponseEntity.ok(ApiResponse.success(company, "Company approved successfully"));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<CompanyResponse>> rejectCompany(
            @PathVariable Long id,
            @RequestParam String reason) {
        CompanyResponse company = adminCompanyService.rejectCompany(id, reason);
        return ResponseEntity.ok(ApiResponse.success(company, "Company rejected"));
    }

    @PutMapping("/{id}/suspend")
    public ResponseEntity<ApiResponse<CompanyResponse>> suspendCompany(@PathVariable Long id) {
        CompanyResponse company = adminCompanyService.suspendCompany(id);
        return ResponseEntity.ok(ApiResponse.success(company, "Company suspended"));
    }
}