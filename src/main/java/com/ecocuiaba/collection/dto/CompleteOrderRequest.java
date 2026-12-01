package com.ecocuiaba.collection.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CompleteOrderRequest {

    @NotNull
    @DecimalMin(value = "0.001", message = "Weight must be greater than 0")
    private BigDecimal weightKg;

    @NotNull
    @Min(1)
    private Integer quantity;
}