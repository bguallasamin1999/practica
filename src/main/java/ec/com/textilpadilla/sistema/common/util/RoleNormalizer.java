package ec.com.textilpadilla.sistema.common.util;

public final class RoleNormalizer {

    private RoleNormalizer() {
    }

    public static String normalize(String rol) {
        if (rol == null) return null;

        String clean = rol.trim();
        if (clean.isBlank()) return null;

        String upper = clean.toUpperCase();
        return upper.startsWith("ROLE_") ? upper : "ROLE_" + upper;
    }
}
