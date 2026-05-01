package backend.modules.tenant;

import backend.modules.memberships.Membership;
import backend.modules.memberships.TenantRole;
import backend.modules.permissions.PermissionCode;
import backend.modules.permissions.RolePermissions;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class TenantAuthorizationService {
    
    private final TenantAccessService tenantAccessService;

    public TenantAuthorizationService(TenantAccessService tenantAccessService) {
        this.tenantAccessService = tenantAccessService;
    }

    public boolean hasRole(Authentication authentication, Long tenantId, TenantRole requiredRole) {
        Membership membership = tenantAccessService.verifyMembership(authentication, tenantId);
        return membership.getRole() == requiredRole;
    }
    
    public boolean hasAnyRole(Authentication authentication, Long tenantId, TenantRole... roles){
        Membership membership = tenantAccessService.verifyMembership(authentication, tenantId);
        
        for (TenantRole role : roles) {
            if (membership.getRole() == role) {
                return true;
            }
        }
        
        return false;
    }

    public boolean hasPermission(
        Authentication authentication,
        Long tenantId,
        PermissionCode permission
    ) {
        Membership membership = tenantAccessService.verifyMembership(authentication, tenantId);
        return RolePermissions.hasPermission(membership.getRole(), permission);
    }

    public Membership getMembership(
        Authentication authentication,
        Long tenantId
    ) {
        return tenantAccessService.verifyMembership(authentication, tenantId);
    }
    
}
