package mn.edu.must.sqat;

// ЛАБ 11 — ХЭСЭГ B2: B1-ийн яг утгын assertion дээр ЗААГ УТГЫН тестүүд нэмсэн.
//
// B1-ийн дараа амьд үлдсэн мутантуудын дийлэнх нь ConditionalsBoundary
// (`>=` -> `>`, `<` -> `<=`) байв: 95, 85, 75, 65 гэсэн "дунд" утгууд хоёр
// операторын ялгааг огт мэдрэхгүй. Тэдгээрийг зөвхөн ЯГ ЗААГ дээрх утга барина.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // =================================================================
    // letterGrade
    // =================================================================

    @Test
    void letterGrade_returnsExactGradeForAllRanges() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @ParameterizedTest(name = "letterGrade({0}) = {1}")
    @CsvSource({
            "100,   A",   // мужийн дээд хил: `score > 100` -> `>=` мутантыг алах
            "90,    A",   // `score >= 90` -> `>` мутантыг алах
            "89.99, B",
            "80,    B",   // `score >= 80` -> `>`
            "79.99, C",
            "70,    C",   // `score >= 70` -> `>`
            "69.99, D",
            "60,    D",   // `score >= 60` -> `>`
            "59.99, F",
            "0,     F"    // мужийн доод хил: `score < 0` -> `<=` мутантыг алах
    })
    @DisplayName("letterGrade boundaries kill ConditionalsBoundary mutants")
    void letterGrade_boundaries(double score, String expected) {
        assertEquals(expected, calc.letterGrade(score));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-0.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(100.01));
    }

    // =================================================================
    // gpa
    // =================================================================

    @Test
    void gpa_returnsExactAverage() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), 1e-9);
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);
    }

    @ParameterizedTest(name = "gpa([{0}]) = {1}")
    @CsvSource({
            "95, 4.0",   // switch case "A"
            "85, 3.0",   // switch case "B"
            "75, 2.0",   // switch case "C"
            "65, 1.0",   // switch case "D"
            "30, 0.0"    // switch default (F)
    })
    @DisplayName("gpa covers every switch branch with an exact value")
    void gpa_singleScorePerSwitchBranch(double score, double expected) {
        assertEquals(expected, calc.gpa(new double[]{score}), 1e-9);
    }

    @Test
    @DisplayName("gpa averages all five grade kinds: (4+3+2+1+0)/5 = 2.0")
    void gpa_allGradeKinds_returns2() {
        assertEquals(2.0, calc.gpa(new double[]{95, 85, 75, 65, 30}), 1e-9);
    }

    @Test
    @DisplayName("gpa divides by length, not by a constant")
    void gpa_dividesByArrayLength() {
        // Нэг ижил дүнг 1, 2, 4 удаа давтахад голч өөрчлөгдөхгүй —
        // энэ нь `total / scores.length` мутацид (математикийн операторууд) мэдрэмтгий.
        assertEquals(4.0, calc.gpa(new double[]{95}), 1e-9);
        assertEquals(4.0, calc.gpa(new double[]{95, 95}), 1e-9);
        assertEquals(4.0, calc.gpa(new double[]{95, 95, 95, 95}), 1e-9);
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    @Test
    @DisplayName("gpa propagates letterGrade validation")
    void gpa_invalidScoreInsideArray_throws() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{95, -1}));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{101}));
    }

    // =================================================================
    // scholarship
    // =================================================================

    @Test
    void scholarship_returnsExactPercent() {
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70, calc.scholarship(3.5, 13, false));
        assertEquals(50, calc.scholarship(3.1, 5, false));
        assertEquals(0, calc.scholarship(2.0, 1, false));
        assertEquals(0, calc.scholarship(4.0, 20, true));
    }

    @ParameterizedTest(name = "scholarship({0}, {1}, false) = {2}")
    @CsvSource({
            // gpa ба credits-ийн заагууд — ConditionalsBoundary мутантуудын бай
            "3.8,  15, 100",   // `gpa >= 3.8` -> `>` ба `credits >= 15` -> `>`
            "3.79, 15,  70",   // голч заагаас дөнгөж доош
            "3.8,  14,  70",   // кредит заагаас дөнгөж доош
            "3.4,  12,  70",   // `gpa >= 3.4` -> `>` ба `credits >= 12` -> `>`
            "3.39, 12,  50",
            "3.4,  11,  50",
            "3.0,   0,  50",   // `gpa >= 3.0` -> `>` ба `credits < 0` -> `<=`
            "2.99, 20,   0",
            "0,     0,   0",   // `gpa < 0` -> `<=` мутантыг алах
            "4,    15, 100"    // `gpa > 4` -> `>=` мутантыг алах
    })
    @DisplayName("scholarship boundaries kill ConditionalsBoundary mutants")
    void scholarship_boundaries(double gpa, int credits, int expected) {
        assertEquals(expected, calc.scholarship(gpa, credits, false));
    }

    @Test
    @DisplayName("violation overrides every other rule")
    void scholarship_violationAlwaysZero() {
        assertEquals(0, calc.scholarship(4.0, 20, true));
        assertEquals(0, calc.scholarship(3.8, 15, true));
        assertEquals(0, calc.scholarship(3.0, 0, true));
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.01, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.01, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }
}
