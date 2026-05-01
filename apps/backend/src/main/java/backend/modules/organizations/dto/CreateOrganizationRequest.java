package backend.modules.organizations.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOrganizationRequest(
    @NotBlank String name,
    @NotBlank String slug
) {}
