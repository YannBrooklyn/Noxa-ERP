package backend.modules.organizations;

import backend.modules.organizations.dto.CreateOrganizationRequest;
import backend.modules.organizations.dto.OrganizationResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {
    
    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    public OrganizationResponse createOrganization(
        Authentication authentication,
        @Valid @RequestBody CreateOrganizationRequest request
    ) {
        return organizationService.createOrganization(authentication, request);
    }

    @GetMapping("/me")
    public List<OrganizationResponse> getMyOrganizations(Authentication authentication) {
        return organizationService.getMyOrganizations(authentication);
    }
}
