package ec.com.textilpadilla.sistema.common.util;

public final class StringUtils {

    private StringUtils() {
    }

    public static String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    public static String capitalize(String value) {
        if (value == null || value.isBlank()) return value;
        String trimmed = value.trim().toLowerCase();
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1);
    }
}
