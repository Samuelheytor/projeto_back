package com.ecocuiaba.point;
import jakarta.validation.constraints.*;
import java.util.Set;
public record PointRequest(
    @NotBlank @Size(max=150) String name,
    @NotBlank @Size(max=1000) String address,
    @NotBlank @Size(max=120) String neighborhood,
    @NotBlank @Size(max=100) String city,
    @Size(max=30) String phone,
    @NotBlank @Size(max=255) String openingHours,
    @NotBlank @Pattern(regexp="DELIVERY|PICKUP|BOTH") String serviceMode,
    @NotEmpty Set<@NotNull @Positive Long> categoryIds,
    @NotNull Boolean active
) {}
