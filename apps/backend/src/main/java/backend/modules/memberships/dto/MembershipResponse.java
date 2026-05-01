package backend.modules.memberships.dto;

public record MembershipResponse(
    Long membershipId,
    Long userId,
    String email,
    String username,
    Long organizationId,
    String organizationName,
    String role,
    boolean active
) {}
