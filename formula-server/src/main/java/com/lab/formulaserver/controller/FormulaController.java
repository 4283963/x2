package com.lab.formulaserver.controller;

import com.lab.formulaserver.dto.CreateFormulaRequest;
import com.lab.formulaserver.dto.FormulaDTO;
import com.lab.formulaserver.service.FormulaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/formulas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FormulaController {

    private final FormulaService formulaService;

    @GetMapping
    public ResponseEntity<List<FormulaDTO>> getAllFormulas() {
        return ResponseEntity.ok(formulaService.getAllFormulas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormulaDTO> getFormulaById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(formulaService.getFormulaById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<FormulaDTO> getFormulaByCode(@PathVariable String code) {
        try {
            return ResponseEntity.ok(formulaService.getFormulaByCode(code));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<FormulaDTO>> getFormulasByCategory(@PathVariable String category) {
        return ResponseEntity.ok(formulaService.getFormulasByCategory(category));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(formulaService.getAllCategories());
    }

    @GetMapping("/search")
    public ResponseEntity<List<FormulaDTO>> searchFormulas(@RequestParam String keyword) {
        return ResponseEntity.ok(formulaService.searchFormulas(keyword));
    }

    @PostMapping
    public ResponseEntity<?> createFormula(@RequestBody CreateFormulaRequest request) {
        try {
            FormulaDTO formula = formulaService.createFormula(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(formula);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFormula(@PathVariable Long id,
                                           @RequestBody CreateFormulaRequest request) {
        try {
            FormulaDTO formula = formulaService.updateFormula(id, request);
            return ResponseEntity.ok(formula);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFormula(@PathVariable Long id) {
        try {
            formulaService.deleteFormula(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
