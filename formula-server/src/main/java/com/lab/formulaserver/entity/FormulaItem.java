package com.lab.formulaserver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "formula_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormulaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formula_id", nullable = false)
    private Formula formula;

    @Column(nullable = false)
    private String reagentName;

    @Column(name = "target_weight", nullable = false)
    private Double targetWeight;

    @Column(nullable = false)
    private String unit;

    private Double tolerance;

    @Column(name = "item_order")
    private Integer order;

    private String notes;
}
