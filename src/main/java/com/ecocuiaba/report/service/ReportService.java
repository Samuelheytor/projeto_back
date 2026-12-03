package com.ecocuiaba.report.service;

import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.collection.entity.CollectionOrder;
import com.ecocuiaba.collection.repository.CollectionOrderRepository;
import com.ecocuiaba.collection.repository.CollectionStatusHistoryRepository;
import java.math.BigDecimal;
import java.time.Duration;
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
    private final CollectionStatusHistoryRepository historyRepository;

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
            BigDecimal weight = orderRepository.sumWeightByCategory(category.getId());
            data.put(category.getCode(), weight != null ? weight : BigDecimal.ZERO);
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
            BigDecimal weight = orderRepository.sumWeightByCompany(company.getId());
            data.put(company.getCorporateName(), weight != null ? weight : BigDecimal.ZERO);
        }
        return ReportResponse.builder()
                .reportType("WASTE_BY_COMPANY")
                .data(data)
                .generatedAt(Instant.now().toString())
                .build();
    }

    @Transactional(readOnly = true)
    public ReportResponse getCollectionEfficiency() {
        var durations = historyRepository.findByToStatus(CollectionStatus.COMPLETED).stream()
                .filter(h -> h.getChangedAt() != null && h.getOrder().getCreatedAt() != null)
                .mapToDouble(h -> Duration.between(h.getOrder().getCreatedAt(), h.getChangedAt()).toMillis() / 3600000.0)
                .filter(hours -> hours >= 0)
                .summaryStatistics();
        Map<String, Object> data = new HashMap<>();
        data.put("completedOrders", durations.getCount());
        data.put("averageHours", durations.getCount() == 0 ? null : durations.getAverage());
        return ReportResponse.builder()
                .reportType("COLLECTION_EFFICIENCY")
                .data(data)
                .generatedAt(Instant.now().toString())
                .build();
    }
}