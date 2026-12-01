package com.ecocuiaba.report.service;

import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.collection.entity.CollectionOrder;
import com.ecocuiaba.collection.repository.CollectionOrderRepository;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.report.dto.ReportResponse;
import com.ecocuiaba.shared.enums.CollectionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final CollectionOrderRepository orderRepository;
    private final CategoryRepository categoryRepository;
    private final CompanyRepository companyRepository;

    @Transactional(readOnly = true)
    public ReportResponse getOrdersByStatus() {
        Map<String, Object> data = new HashMap<>();
        for (CollectionStatus status : CollectionStatus.values()) {
            Long count = orderRepository.countByStatus(status);
            data.put(status.name(), count);
        }
        return ReportResponse.builder()
                .reportType("ORDERS_BY_STATUS")
                .data(data)
                .generatedAt(Instant.now().toString())
                .build();
    }

    @Transactional(readOnly = true)
    public ReportResponse getWasteByCategory() {
        Map<String, Object> data = new HashMap<>();
        List<Category> categories = categoryRepository.findAll();
        for (Category category : categories) {
            Double weight = orderRepository.sumWeightByCategory(category.getId());
            data.put(category.getCode(), weight != null ? weight : 0.0);
        }
        return ReportResponse.builder()
                .reportType("WASTE_BY_CATEGORY")
                .data(data)
                .generatedAt(Instant.now().toString())
                .build();
    }

    @Transactional(readOnly = true)
    public ReportResponse getWasteByCompany() {
        Map<String, Object> data = new HashMap<>();
        List<Company> companies = companyRepository.findAll();
        for (Company company : companies) {
            Double weight = orderRepository.sumWeightByCompany(company.getId());
            data.put(company.getCorporateName(), weight != null ? weight : 0.0);
        }
        return ReportResponse.builder()
                .reportType("WASTE_BY_COMPANY")
                .data(data)
                .generatedAt(Instant.now().toString())
                .build();
    }

    @Transactional(readOnly = true)
    public ReportResponse getCollectionEfficiency() {
        // Simplificado: tempo médio REQUESTED -> COMPLETED
        Map<String, Object> data = new HashMap<>();
        data.put("description", "Average time from REQUESTED to COMPLETED (in hours)");
        data.put("note", "Implementation requires date diff aggregation - placeholder");
        return ReportResponse.builder()
                .reportType("COLLECTION_EFFICIENCY")
                .data(data)
                .generatedAt(Instant.now().toString())
                .build();
    }
}