package com.lab.formulaserver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "weighing_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeighingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "formula_id", nullable = false)
    private Long formulaId;

    @Column(name = "formula_code")
    private String formulaCode;

    @Column(name = "formula_name")
    private String formulaName;

    @Column(name = "item_index", nullable = false)
    private Integer itemIndex;

    @Column(name = "reagent_name", nullable = false)
    private String reagentName;

    @Column(name = "target_weight", nullable = false)
    private Double targetWeight;

    @Column(name = "actual_weight", nullable = false)
    private Double actualWeight;

    @Column(name = "unit", nullable = false)
    private String unit;

    private Double tolerance;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
