package com.cavelagna.repository;

import com.cavelagna.entity.WageHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WageHistoryRepository extends JpaRepository<WageHistory, Long> {

    Page<WageHistory> findByUser_IdOrderByAppliedAtDesc(Long userId, Pageable pageable);
}
