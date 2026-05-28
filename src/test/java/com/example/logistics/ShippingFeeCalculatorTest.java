package com.example.logistics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShippingFeeCalculatorTest {

    private final ShippingFeeCalculator calculator = new ShippingFeeCalculator();

    @Test
    void testWeightLessThanOrEqual1kg_DistanceLessThan10km() {
        double fee = calculator.calculateFee(1, 5);
        assertThat(fee).isEqualTo(50000);
    }

    @Test
    void testWeightIntegerOver1kg_Distance10to50km() {
        double fee = calculator.calculateFee(2, 20);
        assertThat(fee).isEqualTo(50000 + 10000 + 20 * 5000);
    }

    @Test
    void testWeightFractional_DistanceOver50km() {
        double fee = calculator.calculateFee(1.5, 60);
        assertThat(fee).isEqualTo(50000 + 10000 + 60 * 4000);
    }

    @Test
    void testWeightFractional2_DistanceOver50km() {
        double fee = calculator.calculateFee(2.3, 60);
        assertThat(fee).isEqualTo(50000 + 2 * 10000 + 60 * 4000);
    }

    @ParameterizedTest
    @CsvSource({
        "1, 10, 50000, 50000",
        "1, 49, 50000, 245000",
        "1, 50, 50000, 200000",
        "1, 51, 50000, 204000"
    })
    void testDistanceBoundaries(double weight, double distance,
                                double expectedWeightFee, double expectedDistanceFee) {
        double fee = calculator.calculateFee(weight, distance);
        assertThat(fee).isEqualTo(expectedWeightFee + expectedDistanceFee);
    }

    @Test
    void testInvalidWeight_throwsException() {
        assertThatThrownBy(() -> calculator.calculateFee(0, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }

    @Test
    void testInvalidDistance_throwsException() {
        assertThatThrownBy(() -> calculator.calculateFee(1, -5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }

    @Test
    void testBothInvalid_throwsException() {
        assertThatThrownBy(() -> calculator.calculateFee(0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }
}
