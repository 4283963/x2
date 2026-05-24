package com.lab.formulaserver.dto;

import com.lab.formulaserver.entity.FormulaItem;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormulaItemDTO {

    private Long id;
    private String reagentName;
    private Double targetWeight;
    private String unit;
    private Double tolerance;
    private Integer order;
    private String notes;

    public static FormulaItemDTO fromEntity(FormulaItem item) {
        return FormulaItemDTO.builder()
                .id(item.getId())
                .reagentName(item.getReagentName())
                .targetWeight(item.getTargetWeight())
                .unit(item.getUnit())
                .tolerance(item.getTolerance())
                .order(item.getOrder())
                .notes(item.getNotes())
                .build();
    }

    public FormulaItem toEntity() {
        return FormulaItem.builder()
                .reagentName(this.reagentName)
                .targetWeight(this.targetWeight)
                .unit(this.unit)
                .tolerance(this.tolerance)
                .order(this.order)
                .notes(this.notes)
                .build();
    }
}
