package backend.modules.tenant;

import backend.modules.tenant.dto.CurrentTenantDto;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class TenantController {
    
    private final TenantAccessService tenantAccessService;

    public TenantController(TenantAccessService tenantAccessService) {
        this.tenantAccessService = tenantAccessService;
    }

    @GetMapping("/api/tenant/me")
    public CurrentTenantDto getCurrentTenant(
        Authentication authentication,
        @RequestHeader("X-Tenant-Id") Long tenantId
    ) {
        return tenantAccessService.getCurrentTenant(authentication, tenantId);
    }
}
