package com.saludvital.util;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

// Métodos estáticos auxiliares para validar, sanitizar y convertir entradas de texto, fechas y montos
public class ValidationUtil {

    private ValidationUtil() {
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static String safeText(String value) {
        if (value == null) {
            return "";
        }
        return value;
    }

    public static String safeText(String value, String fallback) {
        if (isBlank(value)) {
            return fallback;
        }
        return value;
    }

    public static BigDecimal safeAmount(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value;
    }

    public static LocalDate parseDate(String text) {
        if (isBlank(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), FormatUtil.DATE_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalTime parseTime24(String text) {
        if (isBlank(text)) {
            return null;
        }
        try {
            return LocalTime.parse(text.trim(), FormatUtil.TIME_24H_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // Parsea montos enteros ingresados por usuario eliminando símbolos de moneda y separadores
    public static BigDecimal parseMoney(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        String cleaned = raw.replace("$", "").replace(".", "").replace(",", "").replace(" ", "");
        if (cleaned.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Parsea montos o porcentajes admitiendo decimales con coma o punto
    public static BigDecimal parseDecimalAmount(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        String cleaned = raw.replace("$", "").replace("%", "").replace(".", "").replace(",", ".").replace(" ", "");
        if (cleaned.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String normalizeAsciiLower(String input) {
        if (input == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").toLowerCase();
    }
}
