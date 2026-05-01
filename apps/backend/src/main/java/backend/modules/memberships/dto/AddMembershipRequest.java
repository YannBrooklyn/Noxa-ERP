package backend.modules.memberships.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddMembershipRequest(
    @NotBlank String userEmail,
    @NotNull String role
) {}