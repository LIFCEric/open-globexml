package fr.openglobexml.service.form;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Conversions defensives des valeurs issues des formulaires HTTP.
 */
public final class FormValueParser {

    private FormValueParser() {
    }

    public static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

    public static String cleanUpper(String value) {
        String cleanValue = clean(value);
        return cleanValue != null ? cleanValue.toUpperCase(Locale.ROOT) : null;
    }

    public static String cleanCode(String value) {
        String cleanValue = clean(value);
        return cleanValue != null ? cleanValue.replace(" ", "").replace("\u00A0", "").toUpperCase(Locale.ROOT) : null;
    }

    public static String cleanIdentifier(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < cleanValue.length(); i++) {
            char character = cleanValue.charAt(i);
            if (!Character.isWhitespace(character) && character != '\u00A0') {
                builder.append(character);
            }
        }
        String normalizedValue = builder.toString().toUpperCase(Locale.ROOT);
        return normalizedValue.isEmpty() ? null : normalizedValue;
    }

    public static String cleanAlphanumericIdentifier(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < cleanValue.length(); i++) {
            char character = cleanValue.charAt(i);
            if (Character.isLetterOrDigit(character)) {
                builder.append(character);
            }
        }
        String normalizedValue = builder.toString().toUpperCase(Locale.ROOT);
        return normalizedValue.isEmpty() ? null : normalizedValue;
    }

    public static LocalDate parseLocalDate(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }
        try {
            return LocalDate.parse(cleanValue);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    public static LocalDateTime parseLocalDateTime(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(cleanValue);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    public static BigDecimal parseBigDecimal(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }
        String normalizedValue = cleanValue
                .replace(" ", "")
                .replace("\u00A0", "")
                .replace(',', '.');
        try {
            return new BigDecimal(normalizedValue);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    public static Boolean parseBoolean(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }
        String normalizedValue = cleanValue.toLowerCase(Locale.ROOT);
        return switch (normalizedValue) {
            case "true", "1", "yes", "oui", "on" -> Boolean.TRUE;
            case "false", "0", "no", "non" -> Boolean.FALSE;
            default -> null;
        };
    }

    public static List<String> parseStringList(String[] values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }

        for (String value : values) {
            String cleanValue = clean(value);
            if (cleanValue == null) {
                continue;
            }
            String[] parts = cleanValue.split(",");
            for (String part : parts) {
                String cleanPart = clean(part);
                if (cleanPart != null) {
                    result.add(cleanPart);
                }
            }
        }
        return result;
    }

    public static boolean hasText(String value) {
        return clean(value) != null;
    }
}
