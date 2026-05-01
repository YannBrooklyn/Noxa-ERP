package backend.modules.users;

import backend.modules.users.dto.UserMeResponse;
import backend.modules.memberships.MembershipRepository;
import backend.modules.memberships.Membership;
import backend.modules.users.dto.UserSummaryResponse;
import backend.modules.tenant.TenantAuthorizationService;
import backend.modules.permissions.PermissionCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final TenantAuthorizationService tenantAuthorizationService;

    public UserService(
        UserRepository userRepository,
        MembershipRepository membershipRepository,
        TenantAuthorizationService tenantAuthorizationService
    ) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.tenantAuthorizationService = tenantAuthorizationService; 
    }

    @Transactional
    public UserMeResponse getOrCreateCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated JWT found");
        }

        String keycloakUserId = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("preferred_username");
        String firstName = jwt.getClaimAsString("given_name");
        String lastName = jwt.getClaimAsString("family_name");

        User user = userRepository.findByKeycloakUserId(keycloakUserId)
            .map(existingUser -> updateUserFromJwt(existingUser, email, username, firstName, lastName))
            .orElseGet(() -> createUser(keycloakUserId, email, username, firstName, lastName));

        return toResponse(user);
    }

    private User createUser(
        String keycloakUserId,
        String email,
        String username,
        String firstName,
        String lastName
    ) {
        User user = new User();
        user.setKeycloakUserId(keycloakUserId);
        user.setEmail(email);
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(true);

        return userRepository.save(user);
    }

    private User updateUserFromJwt(
        User user,
        String email,
        String username,
        String firstName,
        String lastName
    ) {
        user.setEmail(email);
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);

        return userRepository.save(user);
    }

    private UserMeResponse toResponse(User user) {
        return new UserMeResponse(
            user.getId(),
            user.getKeycloakUserId(),
            user.getEmail(),
            user.getUsername(),
            user.getFirstName(),
            user.getLastName(),
            user.isActive(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<UserSummaryResponse> listUsersByTenant(Authentication authentication, Long tenantId) {
        boolean allowed = tenantAuthorizationService.hasPermission(
            authentication, 
            tenantId, 
            PermissionCode.USER_READ
        );

        if (!allowed) {
            throw new ResponseStatusException(FORBIDDEN, "USER_READ permission required");
        }

        return membershipRepository.findByOrganizationIdAndActiveTrue(tenantId)
            .stream()
            .map(this::toUserSummary)
            .toList();
    }

    private UserSummaryResponse toUserSummary(Membership membership) {
        var user = membership.getUser();

        return new UserSummaryResponse(
            user.getId(),
            user.getEmail(),
            user.getUsername(),
            user.getFirstName(),
            user.getLastName(),
            membership.getRole().name(),
            user.isActive()
        );
    }
}
