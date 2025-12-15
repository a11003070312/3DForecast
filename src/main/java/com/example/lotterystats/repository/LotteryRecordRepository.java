package com.example.lotterystats.repository;

import com.example.lotterystats.entity.LotteryRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LotteryRecordRepository extends JpaRepository<LotteryRecord, Long> {
    Optional<LotteryRecord> findByPeriod(String period);
    List<LotteryRecord> findAllByOrderByDrawDateAsc();
    
    // For history search
    Page<LotteryRecord> findByPeriodContainingOrNumberContainingOrderByDrawDateDesc(String period, String number, Pageable pageable);
    
    // For export (no pagination)
    List<LotteryRecord> findByPeriodContainingOrNumberContainingOrderByDrawDateDesc(String period, String number);

    // For default history view (no search)
    Page<LotteryRecord> findAllByOrderByDrawDateDesc(Pageable pageable);
}
