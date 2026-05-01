package backend.modules.permissions;

import backend.modules.memberships.TenantRole;

import java.util.Set;

public final class RolePermissions {
    
    private RolePermissions() {}

    public static Set<PermissionCode> getPermissions(TenantRole role) {
        return switch (role) {
            case ADMIN -> Set.of(
                PermissionCode.ORGANIZATION_READ,
                PermissionCode.ORGANIZATION_UPDATE,
                PermissionCode.USER_READ,
                PermissionCode.USER_MANAGE,
                PermissionCode.MEMBERSHIP_READ,
                PermissionCode.MEMBERSHIP_MANAGE
            );

            case MANAGER -> Set.of(
                PermissionCode.ORGANIZATION_READ,
                PermissionCode.USER_READ,
                PermissionCode.MEMBERSHIP_READ
            );
            
            case USER -> Set.of(
                PermissionCode.ORGANIZATION_READ
            );
        };
    }

    public static boolean hasPermission(TenantRole role, PermissionCode permission) {
        return getPermissions(role).contains(permission);
    }
}
