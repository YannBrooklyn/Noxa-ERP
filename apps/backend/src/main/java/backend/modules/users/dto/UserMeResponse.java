package backend.modules.users.dto;

import java.time.Instant;

public record UserMeResponse(
    Long id,
    String keycloakUserId,
    String email,
    String username,
    String firstName,
    String lastName,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) {}

