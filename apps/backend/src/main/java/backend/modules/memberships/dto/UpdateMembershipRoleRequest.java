package backend.modules.memberships.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateMembershipRoleRequest (
    @NotNull String role
) {}
