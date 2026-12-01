package com.ecocuiaba.collection.repository;

import com.ecocuiaba.collection.entity.CollectionStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollectionStatusHistoryRepository extends JpaRepository<CollectionStatusHistory, Long> {

    List<CollectionStatusHistory> findByOrderIdOrderByChangedAtAsc(Long orderId);
}