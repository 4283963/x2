package com.lab.formulaserver.controller;

import com.lab.formulaserver.dto.CreateWeighingRecordRequest;
import com.lab.formulaserver.dto.WeighingRecordDTO;
import com.lab.formulaserver.service.WeighingRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weighing-records")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WeighingRecordController {

    private final WeighingRecordService recordService;

    @PostMapping
    public ResponseEntity<?> createRecord(@RequestBody CreateWeighingRecordRequest request) {
        try {
            WeighingRecordDTO record = recordService.createRecord(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/formula/{formulaId}")
    public ResponseEntity<List<WeighingRecordDTO>> getRecordsByFormulaId(@PathVariable Long formulaId) {
        return ResponseEntity.ok(recordService.getRecordsByFormulaId(formulaId));
    }

    @GetMapping("/formula/{formulaId}/item/{itemIndex}")
    public ResponseEntity<WeighingRecordDTO> getRecord(@PathVariable Long formulaId,
                                                        @PathVariable Integer itemIndex) {
        WeighingRecordDTO record = recordService.getRecordByFormulaAndItem(formulaId, itemIndex);
        if (record != null) {
            return ResponseEntity.ok(record);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/formula/{formulaId}")
    public ResponseEntity<Void> deleteRecordsByFormulaId(@PathVariable Long formulaId) {
        recordService.deleteRecordsByFormulaId(formulaId);
        return ResponseEntity.ok().build();
    }
}
