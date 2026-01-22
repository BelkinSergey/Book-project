package belkin.dev.users;

public record User(
        Long id,

        String login,

        UserRole role
) {
}
