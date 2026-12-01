package com.ecocuiaba.collection.dto;

import com.ecocuiaba.shared.enums.CollectionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusHistoryResponse {
    private Long id;
    private CollectionStatus fromStatus;
    private CollectionStatus toStatus;
    private String changedBy;
    private String note;
    private Instant changedAt;
}