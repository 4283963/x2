package com.lab.formulaserver.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateFormulaRequest {
    private String code;
    private String name;
    private String description;
    private String category;
    private List<FormulaItemDTO> items;
}
