package ec.com.textilpadilla.sistema.security.entity;

public enum TipoEventoSeguridad {
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,
    TOKEN_REFRESH,
    PASSWORD_CHANGED,
    PASSWORD_RESET,
    USER_CREATED,
    USER_UPDATED,
    USER_LOCKED,
    USER_UNLOCKED,
    USER_SUSPENDED,
    USER_ACTIVATED,
    ROLE_CHANGED,
    ROLE_CREATED,
    ROLE_UPDATED,
    MENU_ASSIGNED,
    ACCOUNT_LOCKOUT
}
