package mn.edu.must.sqat;

// ЛАБ 11 — НЭМЭЛТ ДААЛГАВАР (AI өнцөг), 1-Р ШАТ.
// Энэ классыг Google Gemini бичсэн. Өгсөн даалгавар нь зөвхөн:
// "Write a complete JUnit 5 test class for the following Java class...
//  Aim for thorough coverage of all methods."
// Mutation testing, PIT, мутант гэсэн үг огт дурдаагүй — хэмжилт шударга
// байхын тулд. Код нэг ч мөрөөр засагдаагүй, Gemini-ийн гаралт яг хэвээр.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AiScholarshipCalculatorTest {

    private ScholarshipCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ScholarshipCalculator();
    }

    @ParameterizedTest
    @CsvSource({
        "100.0, A",
        "95.5, A",
        "90.0, A",
        "89.9999, B",
        "85.0, B",
        "80.0, B",
        "79.9999, C",
        "75.0, C",
        "70.0, C",
        "69.9999, D",
        "65.0, D",
        "60.0, D",
        "59.9999, F",
        "25.0, F",
        "0.0, F"
    })
    void letterGrade_validBoundaryAndInteriorScores_returnsExpectedGrade(double score, String expected) {
        assertEquals(expected, calculator.letterGrade(score));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.0001, -1.0, -100.0, 100.0001, 101.0, 250.0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void letterGrade_outOfRangeScores_throwsIllegalArgumentException(double invalidScore) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> calculator.letterGrade(invalidScore)
        );
        assertTrue(exception.getMessage().contains("Оноо 0-100 хооронд байх ёстой"));
    }

    @Test
    void letterGrade_nanScore_returnsF() {
        assertEquals("F", calculator.letterGrade(Double.NaN));
    }

    @Test
    void gpa_nullArray_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> calculator.gpa(null)
        );
        assertEquals("Дүнгүй голч бодох боломжгүй", exception.getMessage());
    }

    @Test
    void gpa_emptyArray_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> calculator.gpa(new double[]{})
        );
        assertEquals("Дүнгүй голч бодох боломжгүй", exception.getMessage());
    }

    @Test
    void gpa_allGradesPresent_computesExpectedAverage() {
        double[] scores = {95.0, 85.0, 75.0, 65.0, 50.0};
        assertEquals(2.0, calculator.gpa(scores), 1e-9);
    }

    @Test
    void gpa_singleCourse_returnsGradePoints() {
        assertEquals(4.0, calculator.gpa(new double[]{90.0}), 1e-9);
        assertEquals(0.0, calculator.gpa(new double[]{59.9}), 1e-9);
    }

    @Test
    void gpa_containingInvalidScore_propagatesIllegalArgumentException() {
        double[] scores = {90.0, 105.0, 80.0};
        assertThrows(IllegalArgumentException.class, () -> calculator.gpa(scores));
    }

    @ParameterizedTest
    @CsvSource({
        "-0.01, 15, false",
        "4.01, 15, false",
        "3.5, -1, false",
        "-1.0, -5, true"
    })
    void scholarship_invalidInputs_throwsIllegalArgumentException(double gpa, int credits, boolean hasViolation) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> calculator.scholarship(gpa, credits, hasViolation)
        );
        assertEquals("Буруу оролт", exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
        "4.0, 20, true, 0",
        "3.8, 15, true, 0",
        "3.5, 12, true, 0",
        "3.1, 10, true, 0"
    })
    void scholarship_withViolation_returnsZeroRegardlessOfGpaOrCredits(double gpa, int credits, boolean hasViolation, int expected) {
        assertEquals(expected, calculator.scholarship(gpa, credits, hasViolation));
    }

    @ParameterizedTest
    @CsvSource({
        "3.8, 15, false, 100",
        "4.0, 18, false, 100",
        "3.7999, 15, false, 70",
        "3.8, 14, false, 70",
        "3.4, 12, false, 70",
        "3.75, 12, false, 70",
        "3.3999, 12, false, 50",
        "3.4, 11, false, 50",
        "3.0, 10, false, 50",
        "3.0, 0, false, 50",
        "2.9999, 15, false, 0",
        "2.5, 20, false, 0",
        "0.0, 0, false, 0"
    })
    void scholarship_validBoundariesAndBranches_returnsExpectedPercentage(double gpa, int credits, boolean hasViolation, int expected) {
        assertEquals(expected, calculator.scholarship(gpa, credits, hasViolation));
    }
}
