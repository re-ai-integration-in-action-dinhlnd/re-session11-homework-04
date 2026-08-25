package com.re.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LlmCostCalculator {

    private static final BigDecimal GEMINI_FLASH_INPUT_RATE = new BigDecimal("0.075");
    private static final BigDecimal GEMINI_FLASH_OUTPUT_RATE = new BigDecimal("0.300");
    private static final BigDecimal ONE_MILLION = new BigDecimal("1000000");

    public BigDecimal calculateCost(long inputTokens, long outputTokens, String model) {
        if (!"gemini-2.5-flash".equals(model)) {
            throw new IllegalArgumentException("Unsupported model: " + model);
        }

        BigDecimal inputCost = new BigDecimal(inputTokens)
                .multiply(GEMINI_FLASH_INPUT_RATE)
                .divide(ONE_MILLION, 8, RoundingMode.HALF_UP);
        
        BigDecimal outputCost = new BigDecimal(outputTokens)
                .multiply(GEMINI_FLASH_OUTPUT_RATE)
                .divide(ONE_MILLION, 8, RoundingMode.HALF_UP);

        return inputCost.add(outputCost).setScale(8, RoundingMode.HALF_UP);
    }

    public String formatCost(BigDecimal cost) {
        return "$" + cost.setScale(8, RoundingMode.HALF_UP).toPlainString();
    }
}
