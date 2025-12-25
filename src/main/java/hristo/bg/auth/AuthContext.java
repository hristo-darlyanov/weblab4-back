package hristo.bg.auth;

public record AuthContext(long uid, String login, Role role) {}
