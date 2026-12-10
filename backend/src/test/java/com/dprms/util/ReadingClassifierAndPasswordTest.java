package com.dprms.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for blood sugar classification rules and jBCrypt password verification.
 */
class ReadingClassifierAndPasswordTest {

    @Test
    void fastingAbove126IsAbnormal() {
        assertTrue(ReadingClassifier.isAbnormal(new BigDecimal("126.1"), "Fasting"));
        assertTrue(ReadingClassifier.isAbnormal(new BigDecimal("154.0"), "Fasting"));
        assertEquals(ReadingClassifier.ABNORMAL_HIGH,
                ReadingClassifier.classify(new BigDecimal("154.0"), "Fasting"));
    }

    @Test
    void fastingAtOrBelow126AndAtLeast70IsNormal() {
        assertFalse(ReadingClassifier.isAbnormal(new BigDecimal("126.0"), "Fasting"));
        assertFalse(ReadingClassifier.isAbnormal(new BigDecimal("95.0"), "Fasting"));
        assertFalse(ReadingClassifier.isAbnormal(new BigDecimal("70.0"), "Fasting"));
    }

    @Test
    void anyReadingBelow70IsAbnormalLow() {
        assertTrue(ReadingClassifier.isAbnormal(new BigDecimal("69.9"), "Fasting"));
        assertTrue(ReadingClassifier.isAbnormal(new BigDecimal("62.0"), "After meal"));
        assertTrue(ReadingClassifier.isAbnormal(new BigDecimal("58.0"), "Random"));
        assertEquals(ReadingClassifier.ABNORMAL_LOW,
                ReadingClassifier.classify(new BigDecimal("62.0"), "Random"));
    }

    @Test
    void afterMealAndRandomAbove126AreNormalUnlessBelow70() {
        assertFalse(ReadingClassifier.isAbnormal(new BigDecimal("165.0"), "After meal"));
        assertFalse(ReadingClassifier.isAbnormal(new BigDecimal("140.0"), "Random"));
        assertEquals(ReadingClassifier.NORMAL,
                ReadingClassifier.classify(new BigDecimal("165.0"), "After meal"));
    }

    @Test
    void bcryptHashingAndVerificationWorks() {
        String hash = PasswordUtil.hashPassword("Doctor@123");
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(PasswordUtil.verifyPassword("Doctor@123", hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPassword", hash));
        assertFalse(PasswordUtil.verifyPassword(null, hash));
    }
}
