package backend.modules.memberships;

import backend.modules.memberships.dto.*;
import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipService service;

    public MembershipController(
        MembershipService service
    ) {
        this.service=service;
    }

    @PostMapping
    public MembershipResponse addMembership(
        Authentication auth,

        @RequestHeader("X-Tenant-Id")
        Long tenantId,

        @Valid
        @RequestBody
        AddMembershipRequest request
    ) {
        return service.addUserToTenant(
            auth,
            tenantId,
            request
        );
    }
    
    @GetMapping
    public List<MembershipResponse> list(
        Authentication auth,

        @RequestHeader("X-Tenant-Id")
        Long tenantId
    ){
        return service.listMemberships(
            auth,
            tenantId
        );
    }

    @PatchMapping("/{id}/role")
    public MembershipResponse updateRole(
        Authentication auth,
        
        @RequestHeader("X-Tenant-Id")
        Long tenantId,

        @PathVariable Long id,

        @RequestBody
        UpdateMembershipRoleRequest request
    ) {
        return service.updateRole(
            auth,
            tenantId,
            id,
            request
        );
    }
}
