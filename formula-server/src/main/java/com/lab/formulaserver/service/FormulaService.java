package com.lab.formulaserver.service;

import com.lab.formulaserver.dto.CreateFormulaRequest;
import com.lab.formulaserver.dto.FormulaDTO;
import com.lab.formulaserver.entity.Formula;
import com.lab.formulaserver.entity.FormulaItem;
import com.lab.formulaserver.repository.FormulaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FormulaService {

    private final FormulaRepository formulaRepository;

    public List<FormulaDTO> getAllFormulas() {
        return formulaRepository.findAll().stream()
                .map(FormulaDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public FormulaDTO getFormulaById(Long id) {
        Formula formula = formulaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("配方不存在: " + id));
        return FormulaDTO.fromEntity(formula);
    }

    public FormulaDTO getFormulaByCode(String code) {
        Formula formula = formulaRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("配方不存在: " + code));
        return FormulaDTO.fromEntity(formula);
    }

    public List<FormulaDTO> getFormulasByCategory(String category) {
        return formulaRepository.findByCategory(category).stream()
                .map(FormulaDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<String> getAllCategories() {
        return formulaRepository.findAllCategories();
    }

    public List<FormulaDTO> searchFormulas(String keyword) {
        return formulaRepository.searchByKeyword(keyword).stream()
                .map(FormulaDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public FormulaDTO createFormula(CreateFormulaRequest request) {
        if (request.getCode() == null || request.getCode().trim().isEmpty()) {
            throw new RuntimeException("配方编码不能为空");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new RuntimeException("配方名称不能为空");
        }
        if (formulaRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("配方编码已存在: " + request.getCode());
        }

        Formula formula = Formula.builder()
                .code(request.getCode().trim())
                .name(request.getName().trim())
                .description(request.getDescription())
                .category(request.getCategory())
                .build();

        if (request.getItems() != null) {
            for (var itemDTO : request.getItems()) {
                if (itemDTO.getReagentName() == null || itemDTO.getReagentName().trim().isEmpty()) {
                    throw new RuntimeException("试剂名称不能为空");
                }
                Double targetWeight = itemDTO.getTargetWeight();
                if (targetWeight == null || targetWeight <= 0) {
                    throw new RuntimeException("试剂目标重量必须大于0: " + itemDTO.getReagentName());
                }
                FormulaItem item = FormulaItem.builder()
                        .reagentName(itemDTO.getReagentName().trim())
                        .targetWeight(targetWeight)
                        .unit(itemDTO.getUnit() != null ? itemDTO.getUnit().trim() : "g")
                        .tolerance(itemDTO.getTolerance() != null && itemDTO.getTolerance() > 0 ? itemDTO.getTolerance() : null)
                        .order(itemDTO.getOrder())
                        .notes(itemDTO.getNotes())
                        .build();
                formula.addItem(item);
            }
        }

        Formula saved = formulaRepository.save(formula);
        log.info("创建配方: {}", saved.getCode());
        return FormulaDTO.fromEntity(saved);
    }

    @Transactional
    public FormulaDTO updateFormula(Long id, CreateFormulaRequest request) {
        Formula formula = formulaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("配方不存在: " + id));

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new RuntimeException("配方名称不能为空");
        }

        formula.setName(request.getName().trim());
        formula.setDescription(request.getDescription());
        formula.setCategory(request.getCategory());

        formula.getItems().clear();
        if (request.getItems() != null) {
            for (var itemDTO : request.getItems()) {
                if (itemDTO.getReagentName() == null || itemDTO.getReagentName().trim().isEmpty()) {
                    throw new RuntimeException("试剂名称不能为空");
                }
                Double targetWeight = itemDTO.getTargetWeight();
                if (targetWeight == null || targetWeight <= 0) {
                    throw new RuntimeException("试剂目标重量必须大于0: " + itemDTO.getReagentName());
                }
                FormulaItem item = FormulaItem.builder()
                        .reagentName(itemDTO.getReagentName().trim())
                        .targetWeight(targetWeight)
                        .unit(itemDTO.getUnit() != null ? itemDTO.getUnit().trim() : "g")
                        .tolerance(itemDTO.getTolerance() != null && itemDTO.getTolerance() > 0 ? itemDTO.getTolerance() : null)
                        .order(itemDTO.getOrder())
                        .notes(itemDTO.getNotes())
                        .build();
                formula.addItem(item);
            }
        }

        Formula saved = formulaRepository.save(formula);
        log.info("更新配方: {}", saved.getCode());
        return FormulaDTO.fromEntity(saved);
    }

    @Transactional
    public void deleteFormula(Long id) {
        if (!formulaRepository.existsById(id)) {
            throw new RuntimeException("配方不存在: " + id);
        }
        formulaRepository.deleteById(id);
        log.info("删除配方: {}", id);
    }
}
