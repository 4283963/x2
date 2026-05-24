package com.lab.formulaserver.service;

import com.lab.formulaserver.dto.CreateWeighingRecordRequest;
import com.lab.formulaserver.dto.WeighingRecordDTO;
import com.lab.formulaserver.entity.Formula;
import com.lab.formulaserver.entity.FormulaItem;
import com.lab.formulaserver.entity.WeighingRecord;
import com.lab.formulaserver.repository.FormulaRepository;
import com.lab.formulaserver.repository.WeighingRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeighingRecordService {

    private final WeighingRecordRepository recordRepository;
    private final FormulaRepository formulaRepository;

    @Transactional
    public WeighingRecordDTO createRecord(CreateWeighingRecordRequest request) {
        if (request.getFormulaId() == null) {
            throw new RuntimeException("配方ID不能为空");
        }
        if (request.getItemIndex() == null) {
            throw new RuntimeException("试剂序号不能为空");
        }
        if (request.getActualWeight() == null || request.getActualWeight().isNaN() || request.getActualWeight() <= 0) {
            throw new RuntimeException("实际重量必须是大于0的有效数字");
        }

        Formula formula = formulaRepository.findById(request.getFormulaId())
                .orElseThrow(() -> new RuntimeException("配方不存在: " + request.getFormulaId()));

        List<FormulaItem> items = formula.getItems();
        if (items == null || request.getItemIndex() < 0 || request.getItemIndex() >= items.size()) {
            throw new RuntimeException("试剂序号超出范围: " + request.getItemIndex());
        }

        FormulaItem item = items.get(request.getItemIndex());

        List<WeighingRecord> existingRecords = recordRepository
                .findByFormulaIdAndItemIndex(request.getFormulaId(), request.getItemIndex());
        if (!existingRecords.isEmpty()) {
            recordRepository.deleteAll(existingRecords);
            log.debug("删除旧的称量记录: formulaId={}, itemIndex={}", 
                    request.getFormulaId(), request.getItemIndex());
        }

        WeighingRecord record = WeighingRecord.builder()
                .formulaId(formula.getId())
                .formulaCode(formula.getCode())
                .formulaName(formula.getName())
                .itemIndex(request.getItemIndex())
                .reagentName(item.getReagentName())
                .targetWeight(item.getTargetWeight())
                .actualWeight(request.getActualWeight())
                .unit(item.getUnit())
                .tolerance(item.getTolerance())
                .build();

        WeighingRecord saved = recordRepository.save(record);
        log.info("保存称量记录: 配方={}, 试剂={}, 重量={}{}",
                formula.getCode(), item.getReagentName(), 
                request.getActualWeight(), item.getUnit());

        return WeighingRecordDTO.fromEntity(saved);
    }

    public List<WeighingRecordDTO> getRecordsByFormulaId(Long formulaId) {
        return recordRepository.findByFormulaIdOrderByItemIndexAsc(formulaId).stream()
                .map(WeighingRecordDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public WeighingRecordDTO getRecordByFormulaAndItem(Long formulaId, Integer itemIndex) {
        List<WeighingRecord> records = recordRepository
                .findByFormulaIdAndItemIndex(formulaId, itemIndex);
        if (records.isEmpty()) {
            return null;
        }
        return WeighingRecordDTO.fromEntity(records.get(0));
    }

    @Transactional
    public void deleteRecordsByFormulaId(Long formulaId) {
        recordRepository.deleteByFormulaId(formulaId);
        log.info("删除配方的称量记录: formulaId={}", formulaId);
    }
}
