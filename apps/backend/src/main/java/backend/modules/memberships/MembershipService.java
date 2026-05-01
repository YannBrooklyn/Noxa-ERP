package backend.modules.memberships;

import backend.modules.memberships.dto.*;
import backend.modules.tenant.TenantAuthorizationService;
import backend.modules.users.User;
import backend.modules.users.UserRepository;
import backend.modules.permissions.PermissionCode;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
public class MembershipService {
    
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final TenantAuthorizationService authz;

    public MembershipService (
        MembershipRepository membershipRepository,
        UserRepository userRepository,
        TenantAuthorizationService authz
    ) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.authz = authz;
    }

    @Transactional
    public MembershipResponse addUserToTenant(
        Authentication authentication,
        Long tenantId,
        AddMembershipRequest request
    ) {

        requirePermission(authentication, tenantId, PermissionCode.MEMBERSHIP_MANAGE);

        User user = userRepository
            .findByEmail(request.userEmail())
            .orElseThrow(() ->
                new ResponseStatusException(
                    NOT_FOUND,
                    "User not found"
                ));
        if (membershipRepository.existsByUserIdAndOrganizationId(
            user.getId(),
            tenantId
        )) {
            throw new ResponseStatusException(
                CONFLICT,
                "User already belongs to tenant"
            );
        }

        Membership membership = new Membership();
        membership.setUser(user);
        membership.setOrganization(
            authz.getMembership(authentication, tenantId)
                .getOrganization()  
        );
        membership.setRole(
            TenantRole.valueOf(request.role())
        );

        membership.setActive(true);

        Membership saved=
            membershipRepository.save(membership);
        
        return toResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public List<MembershipResponse> listMemberships(
        Authentication authentication,
        Long tenantId
    ) {
        requirePermission(authentication, tenantId, PermissionCode.MEMBERSHIP_READ);

        return membershipRepository
            .findByOrganizationIdAndActiveTrue(tenantId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public MembershipResponse updateRole(
        Authentication authentication,
        Long tenantId,
        Long membershipId,
        UpdateMembershipRoleRequest request
    ) {
        requirePermission(authentication, tenantId, PermissionCode.MEMBERSHIP_MANAGE);
        
        Membership membership=
            membershipRepository.findById(membershipId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        NOT_FOUND,
                        "Membership not found"
                    ));
        membership.setRole(
            TenantRole.valueOf(request.role())
        );

        Membership saved=
            membershipRepository.save(membership);
        
        return toResponse(saved);
    }

    private void requirePermission(
        Authentication auth,
        Long tenantId,
        PermissionCode permission
    ) {
        boolean allowed=
            authz.hasPermission(
                auth,
                tenantId,
                permission
            );
        if(!allowed) {
            throw new ResponseStatusException(
                FORBIDDEN,
                permission.name() + " permission required"
            );
        }
    }

    private MembershipResponse toResponse(
        Membership m
    ){
        return new MembershipResponse(
            m.getId(),
            m.getUser().getId(),
            m.getUser().getEmail(),
            m.getUser().getUsername(),
            m.getOrganization().getId(),
            m.getOrganization().getName(),
            m.getRole().name(),
            m.isActive()
        );
    }
}
