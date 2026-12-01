package com.rpgle.lexer;

public class SourceFormatDetector {

    public SourceFormat detect(String source) {

        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException(
                "RPGLE source cannot be empty."
            );
        }

        String normalizedSource = source.stripLeading();

        if (normalizedSource.startsWith("\uFEFF")) {
            normalizedSource = normalizedSource.substring(1)
                    .stripLeading();
        }

        String firstLine = normalizedSource.split("\\R", 2)[0]
                .trim();

        if (firstLine.equalsIgnoreCase("**FREE")) {
            return SourceFormat.FREE;
        }

        return SourceFormat.FIXED;
    }
}