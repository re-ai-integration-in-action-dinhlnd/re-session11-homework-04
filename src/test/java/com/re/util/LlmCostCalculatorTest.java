package com.re.util;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LlmCostCalculatorTest {

    private final LlmCostCalculator calculator = new LlmCostCalculator();

    @Test
    public void testCalculateCost_TestCase1() {
        // Given
        long inputTokens = 15000;
        long outputTokens = 1200;
        String model = "gemini-2.5-flash";

        // Expected Calculation:
        // Input: 15,000 * 0.075 / 1,000,000 = 0.001125
        // Output: 1,200 * 0.300 / 1,000,000 = 0.000360
        // Total = 0.001485
        BigDecimal expectedCost = new BigDecimal("0.00148500");
        String expectedFormat = "$0.00148500";

        // When
        BigDecimal actualCost = calculator.calculateCost(inputTokens, outputTokens, model);
        String actualFormat = calculator.formatCost(actualCost);

        // Then
        assertEquals(0, expectedCost.compareTo(actualCost), "Cost calculation mismatch for Test Case 1");
        assertEquals(expectedFormat, actualFormat, "Format mismatch for Test Case 1");
    }

    @Test
    public void testCalculateCost_TestCase2() {
        // Given
        long inputTokens = 250000;
        long outputTokens = 45000;
        String model = "gemini-2.5-flash";

        // Expected Calculation:
        // Input: 250,000 * 0.075 / 1,000,000 = 0.01875
        // Output: 45,000 * 0.300 / 1,000,000 = 0.0135
        // Total = 0.03225
        BigDecimal expectedCost = new BigDecimal("0.03225000");
        String expectedFormat = "$0.03225000";

        // When
        BigDecimal actualCost = calculator.calculateCost(inputTokens, outputTokens, model);
        String actualFormat = calculator.formatCost(actualCost);

        // Then
        assertEquals(0, expectedCost.compareTo(actualCost), "Cost calculation mismatch for Test Case 2");
        assertEquals(expectedFormat, actualFormat, "Format mismatch for Test Case 2");
    }

    @Test
    public void testCalculateCost_InvalidModel() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.calculateCost(100, 100, "gpt-4");
        });
    }
}
