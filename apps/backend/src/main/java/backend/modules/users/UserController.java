package backend.modules.users;

import backend.modules.users.dto.UserMeResponse;
import backend.modules.users.dto.UserSummaryResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UserController {
    
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/users/me")
    public UserMeResponse getMyUser(Authentication authentication) {
        return userService.getOrCreateCurrentUser(authentication);
    }

    @GetMapping("/api/users")
    public List<UserSummaryResponse> listUsersByTenant(
        Authentication authentication,
        @RequestHeader("X-Tenant-Id") Long tenantId
    ) {
        return userService.listUsersByTenant(authentication, tenantId);
    }
}
