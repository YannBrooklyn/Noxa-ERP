package backend.modules.users.dto;

public record UserSummaryResponse(
    Long id,
    String email,
    String username,
    String firstName,
    String lastName,
    String role,
    boolean active
) {
}