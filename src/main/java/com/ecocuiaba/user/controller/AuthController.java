package com.ecocuiaba.user.controller;

import com.ecocuiaba.shared.dto.ApiResponse;
import com.ecocuiaba.user.dto.AuthResponse;
import com.ecocuiaba.user.dto.LoginRequest;
import com.ecocuiaba.user.dto.RegisterCitizenRequest;
import com.ecocuiaba.user.dto.RegisterCompanyRequest;
import com.ecocuiaba.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/citizen")
    public ResponseEntity<ApiResponse<AuthResponse>> registerCitizen(@Valid @RequestBody RegisterCitizenRequest request) {
        AuthResponse response = authService.registerCitizen(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Citizen registered successfully"));
    }

    @PostMapping("/register/company")
    public ResponseEntity<ApiResponse<AuthResponse>> registerCompany(@Valid @RequestBody RegisterCompanyRequest request) {
        AuthResponse response = authService.registerCompany(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Company registered successfully. Pending admin approval."));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }
}