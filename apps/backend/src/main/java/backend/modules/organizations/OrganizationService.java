package backend.modules.organizations;

import backend.modules.memberships.Membership;
import backend.modules.memberships.MembershipRepository;
import backend.modules.memberships.TenantRole;
import backend.modules.organizations.dto.CreateOrganizationRequest;
import backend.modules.organizations.dto.OrganizationResponse;
import backend.modules.users.User;
import backend.modules.users.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrganizationService {
    
    private final OrganizationRepository organizationRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public OrganizationService(
        OrganizationRepository organizationRepository,
        MembershipRepository membershipRepository,
        UserRepository userRepository
    ) {
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrganizationResponse createOrganization(
        Authentication authentication,
        CreateOrganizationRequest request
    ) {
        User currentUser = getCurrentUser(authentication);
        
        if (organizationRepository.existsBySlug(request.slug())) {
            throw new IllegalStateException("Organization slug already exists");
        }

        Organization organization = new Organization();
        organization.setName(request.name());
        organization.setSlug(request.slug());
        organization.setActive(true);

        Organization savedOrganization = organizationRepository.save(organization);

        Membership membership = new Membership();
        membership.setUser(currentUser);
        membership.setOrganization(savedOrganization);
        membership.setRole(TenantRole.ADMIN);
        membership.setActive(true);

        membershipRepository.save(membership);

        return toResponse(savedOrganization, TenantRole.ADMIN);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> getMyOrganizations(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        return membershipRepository.findByUserIdAndActiveTrue(currentUser.getId())
            .stream()
            .map(membership -> toResponse(
                membership.getOrganization(),
                membership.getRole()
            ))
            .toList();
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated JWT found");
        }
        return userRepository.findByKeycloakUserId(jwt.getSubject())
            .orElseThrow(() -> new IllegalStateException("Local user not found. Call /api/users/me first."));
    }

    private OrganizationResponse toResponse(Organization organization, TenantRole role) {
        return new OrganizationResponse(
            organization.getId(),
            organization.getName(),
            organization.getSlug(),
            organization.isActive(),
            role.name(),
            organization.getCreatedAt(),
            organization.getUpdatedAt()
        );
    }
}
