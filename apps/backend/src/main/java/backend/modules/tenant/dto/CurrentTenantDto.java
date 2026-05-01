package backend.modules.tenant.dto;

public record CurrentTenantDto (
    Long tenantId,
    String tenantName,
    String tenantSlug,
    String role
) {}
