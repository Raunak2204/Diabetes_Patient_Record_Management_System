package com.dprms.util;

import com.dprms.model.Reading;
import java.math.BigDecimal;

/**
 * Classifies blood sugar readings as Normal or Abnormal based on clinic rules:
 * - Fasting > 126 mg/dL -> Abnormal (High)
 * - Any reading < 70 mg/dL -> Abnormal (Low)
 * - Everything else -> Normal
 */
public final class ReadingClassifier {

    public static final BigDecimal FASTING_HIGH_LIMIT = new BigDecimal("126.0");
    public static final BigDecimal LOW_LIMIT = new BigDecimal("70.0");

    public static final String NORMAL = "Normal";
    public static final String ABNORMAL_HIGH = "Abnormal (High Fasting)";
    public static final String ABNORMAL_LOW = "Abnormal (Low)";

    private ReadingClassifier() {
    }

    /**
     * Returns true if the given reading falls into an abnormal range.
     */
    public static boolean isAbnormal(Reading reading) {
        if (reading == null) {
            return false;
        }
        return isAbnormal(reading.getValue(), reading.getReadingType());
    }

    /**
     * Returns true if the blood sugar value and type represent an abnormal reading.
     */
    public static boolean isAbnormal(BigDecimal value, String readingType) {
        if (value == null) {
            return false;
        }
        if (value.compareTo(LOW_LIMIT) < 0) {
            return true;
        }
        return "Fasting".equalsIgnoreCase(readingType)
                && value.compareTo(FASTING_HIGH_LIMIT) > 0;
    }

    /**
     * Returns a human-readable classification label for tables and tooltips.
     */
    public static String classify(BigDecimal value, String readingType) {
        if (value == null) {
            return NORMAL;
        }
        if (value.compareTo(LOW_LIMIT) < 0) {
            return ABNORMAL_LOW;
        }
        if ("Fasting".equalsIgnoreCase(readingType)
                && value.compareTo(FASTING_HIGH_LIMIT) > 0) {
            return ABNORMAL_HIGH;
        }
        return NORMAL;
    }
}
