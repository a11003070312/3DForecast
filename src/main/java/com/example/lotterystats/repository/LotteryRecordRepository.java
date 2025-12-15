package com.example.lotterystats.repository;

import com.example.lotterystats.entity.LotteryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LotteryRecordRepository extends JpaRepository<LotteryRecord, Long> {
    Optional<LotteryRecord> findByPeriod(String period);
    List<LotteryRecord> findAllByOrderByDrawDateAsc();
}
