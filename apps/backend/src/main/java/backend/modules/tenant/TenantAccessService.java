package backend.modules.tenant;

import backend.modules.memberships.Membership;
import backend.modules.memberships.MembershipRepository;
import backend.modules.tenant.dto.CurrentTenantDto;
import backend.modules.users.User;
import backend.modules.users.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantAccessService {
    
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;

    public TenantAccessService(UserRepository userRepository, MembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public Membership verifyMembership(Authentication authentication, Long tenantId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated JWT found");
        }

        String keycloakUserId = jwt.getSubject();

        User user = userRepository.findByKeycloakUserId(keycloakUserId)
            .orElseThrow(() -> new IllegalStateException("Local user not found"));

        return membershipRepository
            .findByUserIdAndOrganizationIdAndActiveTrue(user.getId(), tenantId)
            .orElseThrow(() -> new IllegalStateException("User does not belong to this tenant"));
    }

    @Transactional(readOnly = true)
    public CurrentTenantDto getCurrentTenant(Authentication authentication, Long tenantId) {
        Membership membership = verifyMembership(authentication, tenantId);

        return new CurrentTenantDto(
            membership.getOrganization().getId(),
            membership.getOrganization().getName(),
            membership.getOrganization().getSlug(),
            membership.getRole().name()
        );
    }

}
