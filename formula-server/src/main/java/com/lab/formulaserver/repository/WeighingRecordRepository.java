package com.lab.formulaserver.repository;

import com.lab.formulaserver.entity.WeighingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface WeighingRecordRepository extends JpaRepository<WeighingRecord, Long> {

    List<WeighingRecord> findByFormulaIdOrderByItemIndexAsc(Long formulaId);

    List<WeighingRecord> findByFormulaIdAndItemIndex(Long formulaId, Integer itemIndex);

    List<WeighingRecord> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    void deleteByFormulaId(Long formulaId);
}
