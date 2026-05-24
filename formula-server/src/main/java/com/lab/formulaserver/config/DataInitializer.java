package com.lab.formulaserver.config;

import com.lab.formulaserver.entity.Formula;
import com.lab.formulaserver.entity.FormulaItem;
import com.lab.formulaserver.repository.FormulaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final FormulaRepository formulaRepository;

    @Override
    public void run(String... args) {
        if (formulaRepository.count() > 0) {
            return;
        }

        log.info("初始化示例配方数据...");

        Formula formula1 = createFormula(
                "F001",
                "磷酸盐缓冲液(PBS)",
                "常用生物学缓冲液",
                "缓冲液",
                new String[][]{
                        {"氯化钠", "8.0", "g", "0.01"},
                        {"氯化钾", "0.2", "g", "0.005"},
                        {"磷酸氢二钠", "1.44", "g", "0.01"},
                        {"磷酸二氢钾", "0.24", "g", "0.005"}
                }
        );
        formulaRepository.save(formula1);

        Formula formula2 = createFormula(
                "F002",
                "Tris-HCl缓冲液",
                "蛋白质电泳常用缓冲液",
                "缓冲液",
                new String[][]{
                        {"Tris碱", "12.1", "g", "0.05"},
                        {"浓盐酸", "适量", "mL", null},
                        {"蒸馏水", "800", "mL", "10.0"}
                }
        );
        formulaRepository.save(formula2);

        Formula formula3 = createFormula(
                "F003",
                "LB培养基",
                "细菌培养培养基",
                "培养基",
                new String[][]{
                        {"胰蛋白胨", "10.0", "g", "0.1"},
                        {"酵母提取物", "5.0", "g", "0.05"},
                        {"氯化钠", "10.0", "g", "0.1"}
                }
        );
        formulaRepository.save(formula3);

        Formula formula4 = createFormula(
                "F004",
                "DNA提取缓冲液",
                "基因组DNA提取用",
                "分子生物学",
                new String[][]{
                        {"Tris-HCl(pH8.0)", "100", "mM", "5"},
                        {"EDTA(pH8.0)", "50", "mM", "2"},
                        {"NaCl", "1.4", "M", "0.05"},
                        {"CTAB", "2", "%", "0.1"}
                }
        );
        formulaRepository.save(formula4);

        Formula formula5 = createFormula(
                "F005",
                "电泳缓冲液(TAE)",
                "核酸电泳用",
                "分子生物学",
                new String[][]{
                        {"Tris碱", "4.84", "g", "0.05"},
                        {"冰乙酸", "1.14", "mL", "0.02"},
                        {"EDTA(0.5M,pH8.0)", "2", "mL", "0.1"}
                }
        );
        formulaRepository.save(formula5);

        Formula formula6 = createFormula(
                "F006",
                "细胞冻存液",
                "细胞长期保存用",
                "细胞培养",
                new String[][]{
                        {"DMSO", "10", "%", "0.5"},
                        {"胎牛血清", "90", "%", "2.0"}
                }
        );
        formulaRepository.save(formula6);

        log.info("示例配方数据初始化完成，共 {} 条", formulaRepository.count());
    }

    private Formula createFormula(String code, String name, String description,
                                   String category, String[][] items) {
        Formula formula = Formula.builder()
                .code(code)
                .name(name)
                .description(description)
                .category(category)
                .build();

        for (int i = 0; i < items.length; i++) {
            String[] item = items[i];
            Double targetWeight = parseWeight(item[1]);
            Double tolerance = parseTolerance(item[3]);
            FormulaItem formulaItem = FormulaItem.builder()
                    .reagentName(item[0])
                    .targetWeight(targetWeight != null ? targetWeight : 0.0)
                    .unit(item[2] != null ? item[2] : "g")
                    .tolerance(tolerance)
                    .order(i + 1)
                    .build();
            formula.addItem(formulaItem);
        }

        return formula;
    }

    private Double parseWeight(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            log.warn("无法解析重量值: {}, 使用 null 替代", value);
            return null;
        }
    }

    private Double parseTolerance(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            log.warn("无法解析容差值: {}, 使用 null 替代", value);
            return null;
        }
    }
}
