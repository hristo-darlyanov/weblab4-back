package hristo.bg.auth;

public enum Role {
    FREE, PREMIUM, SUPER_PREMIUM;

    public static Role fromString(String s) {
        try { return Role.valueOf(s); } catch (Exception e) { return FREE; }
    }
}
