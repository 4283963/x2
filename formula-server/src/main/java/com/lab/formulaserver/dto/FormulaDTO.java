package com.lab.formulaserver.dto;

import com.lab.formulaserver.entity.Formula;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormulaDTO {

    private Long id;
    private String code;
    private String name;
    private String description;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<FormulaItemDTO> items;

    public static FormulaDTO fromEntity(Formula formula) {
        List<FormulaItemDTO> itemDTOs = new ArrayList<>();
        if (formula.getItems() != null) {
            itemDTOs = formula.getItems().stream()
                    .filter(item -> item != null)
                    .map(FormulaItemDTO::fromEntity)
                    .sorted((a, b) -> Integer.compare(
                            a.getOrder() != null ? a.getOrder() : 0,
                            b.getOrder() != null ? b.getOrder() : 0))
                    .collect(Collectors.toList());
        }
        return FormulaDTO.builder()
                .id(formula.getId())
                .code(formula.getCode())
                .name(formula.getName())
                .description(formula.getDescription())
                .category(formula.getCategory())
                .createdAt(formula.getCreatedAt())
                .updatedAt(formula.getUpdatedAt())
                .items(itemDTOs)
                .build();
    }
}
