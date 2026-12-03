package com.transport.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {
    @Test void requireValidTime_validTime_doesNotThrow() { assertDoesNotThrow(() -> InputValidator.requireValidTime("08:30")); }
    @Test void requireValidTime_invalidTime_throwsException() { assertThrows(IllegalArgumentException.class, () -> InputValidator.requireValidTime("25:90")); }
    @Test void requireNonBlank_nullValue_throwsException() { assertThrows(IllegalArgumentException.class, () -> InputValidator.requireNonBlank(null,"name")); }
}
