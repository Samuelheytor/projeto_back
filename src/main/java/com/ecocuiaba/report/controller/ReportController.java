package com.ecocuiaba.report.controller;

import com.ecocuiaba.report.dto.ReportResponse;
import com.ecocuiaba.report.service.ReportService;
import com.ecocuiaba.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/orders-by-status")
    public ResponseEntity<ApiResponse<ReportResponse>> getOrdersByStatus() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getOrdersByStatus()));
    }

    @GetMapping("/waste-by-category")
    public ResponseEntity<ApiResponse<ReportResponse>> getWasteByCategory() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getWasteByCategory()));
    }

    @GetMapping("/waste-by-company")
    public ResponseEntity<ApiResponse<ReportResponse>> getWasteByCompany() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getWasteByCompany()));
    }

    @GetMapping("/collection-efficiency")
    public ResponseEntity<ApiResponse<ReportResponse>> getCollectionEfficiency() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getCollectionEfficiency()));
    }
}