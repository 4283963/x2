package com.lab.formulaserver.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateWeighingRecordRequest {
    private Long formulaId;
    private Integer itemIndex;
    private Double actualWeight;
}
