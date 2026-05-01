package backend.modules.organizations.dto;

import java.time.Instant;

public record OrganizationResponse(
    Long id,
    String name,
    String slug,
    boolean active,
    String role,
    Instant createdAt,
    Instant updatedAt
) {}
