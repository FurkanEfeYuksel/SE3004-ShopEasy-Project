package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 1 – Specification-Based Testing (Chapter 2)
 *
 * <p>Target class: {@link PriceCalculator}
 *
 * <p>Your goal is to test {@code PriceCalculator.calculate(basePrice, discountRate, taxRate)}
 * using the domain testing technique from Chapter 2:
 * <ol>
 *   <li>Identify equivalence partitions for each input dimension.</li>
 *   <li>Identify boundary values between partitions (on-point / off-point).</li>
 *   <li>Write at least 10 meaningful test cases that cover both partitions and boundaries.</li>
 *   <li>Use {@code @ParameterizedTest} with {@code @CsvSource} for tests that share structure.</li>
 *   <li>Add a comment above each test method explaining which partition or boundary it covers.</li>
 * </ol>
 *
 * <h3>Input dimensions to consider</h3>
 * <ul>
 *   <li><b>basePrice</b>  – zero, positive, very large</li>
 *   <li><b>discountRate</b> – 0 (no discount), (0,100) typical, 100 (full discount)</li>
 *   <li><b>taxRate</b>    – 0 (no tax), (0,100) typical, 100 (100% tax)</li>
 * </ul>
 */
class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    // -----------------------------------------------------------------------
    // TODO: Write your tests below.


    @Test
    void testCalculate_ZeroPriceAlwaysReturnsZero() {
        assertThat(calculator.calculate(0, 20, 10)).isEqualTo(0.0);
    }

    @Test
    void testCalculate_ZeroDiscountAndZeroTax() {
        double result = calculator.calculate(100, 0, 0);
        assertThat(result).isEqualTo(100.0);
    }

    @Test
    void testCalculate_DiscountRateHundredMeansFullDiscount() {
        double result = calculator.calculate(100, 100, 18);
        assertThat(result).isEqualTo(0.0);
    }

    @Test
    void testCalculate_TaxRateHundredDoublesDiscountedPrice() {
        double result = calculator.calculate(100, 0, 100);
        assertThat(result).isEqualTo(200.0);
    }

    @ParameterizedTest(name = "base={0}, disc={1}%, tax={2}% => expected={3}")
    @CsvSource({
            "100.0, 10.0, 20.0, 108.0",
            "200.0,  5.0, 10.0, 209.0",
            "50.0,  50.0,  8.0,  27.0"
    })
    void testCalculate_TypicalValues(double base, double disc, double tax, double expected) {
        assertThat(calculator.calculate(base, disc, tax)).isCloseTo(expected, within(0.001));
    }

    @Test
    void testConvenienceMethods_ApplyOnlyDiscountOrTax() {
        assertThat(calculator.applyDiscountOnly(100, 15)).isEqualTo(85.0);

        assertThat(calculator.applyTaxOnly(100, 18)).isEqualTo(118.0);
    }

    @ParameterizedTest(name = "Invalid inputs: base={0}, disc={1}, tax={2}")
    @CsvSource({
            "-10.0,  10.0,  18.0",
            "100.0,  -5.0,  18.0",
            "100.0,  10.0,  -1.0",
            "100.0, 101.0,  18.0",
            "100.0,  10.0, 101.0"
    })
    void testCalculate_InvalidInputs_ShouldFailContract(double base, double disc, double tax) {
        assertThatThrownBy(() -> calculator.calculate(base, disc, tax))
                .isInstanceOf(AssertionError.class);
    }
}

