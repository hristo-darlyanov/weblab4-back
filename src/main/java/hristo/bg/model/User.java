package hristo.bg.model;

public record User(long id, String login, String passwordHash, String role) {}
