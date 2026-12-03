package com.ecocuiaba.collection.repository;

import com.ecocuiaba.collection.entity.CollectionStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import com.ecocuiaba.shared.enums.CollectionStatus;

@Repository
public interface CollectionStatusHistoryRepository extends JpaRepository<CollectionStatusHistory, Long> {

    List<CollectionStatusHistory> findByOrderIdOrderByChangedAtAsc(Long orderId);
    List<CollectionStatusHistory> findByToStatus(CollectionStatus status);
}