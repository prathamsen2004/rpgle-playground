
package com.rpgle.lexer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SourceFormatDetectorTest {

    private final SourceFormatDetector detector =
            new SourceFormatDetector();

    @Test
    void shouldDetectFreeFormat() {
        String source = """
                **FREE
                DCL-S NAME VARCHAR(30);
                """;

        assertEquals(SourceFormat.FREE, detector.detect(source));
    }

    @Test
    void shouldDetectFreeFormatCaseInsensitively() {
        String source = "**free\nDSPLY 'Hello';";

        assertEquals(SourceFormat.FREE, detector.detect(source));
    }

    @Test
    void shouldDetectFixedFormatByDefault() {
        String source = "     D NAME           S             30A";

        assertEquals(SourceFormat.FIXED, detector.detect(source));
    }

    @Test
    void shouldRejectEmptySource() {
        assertThrows(
                IllegalArgumentException.class,
                () -> detector.detect("")
        );
    }

    @Test
    void shouldRejectNullSource() {
        assertThrows(
                IllegalArgumentException.class,
                () -> detector.detect(null)
        );
    }
}
