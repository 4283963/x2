package com.lab.formulaserver.dto;

import com.lab.formulaserver.entity.WeighingRecord;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeighingRecordDTO {

    private Long id;
    private Long formulaId;
    private String formulaCode;
    private String formulaName;
    private Integer itemIndex;
    private String reagentName;
    private Double targetWeight;
    private Double actualWeight;
    private String unit;
    private Double tolerance;
    private LocalDateTime createdAt;

    public static WeighingRecordDTO fromEntity(WeighingRecord record) {
        return WeighingRecordDTO.builder()
                .id(record.getId())
                .formulaId(record.getFormulaId())
                .formulaCode(record.getFormulaCode())
                .formulaName(record.getFormulaName())
                .itemIndex(record.getItemIndex())
                .reagentName(record.getReagentName())
                .targetWeight(record.getTargetWeight())
                .actualWeight(record.getActualWeight())
                .unit(record.getUnit())
                .tolerance(record.getTolerance())
                .createdAt(record.getCreatedAt())
                .build();
    }
}
