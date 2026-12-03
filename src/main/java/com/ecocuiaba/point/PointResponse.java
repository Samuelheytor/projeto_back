package com.ecocuiaba.point;
import com.ecocuiaba.category.dto.CategoryResponse;
import java.util.List;
public record PointResponse(Long id, Long companyId, String companyName, String name, String address,
    String neighborhood, String city, String phone, String openingHours, String serviceMode,
    boolean active, List<CategoryResponse> categories) {}
