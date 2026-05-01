package backend.modules.auth.service;

import backend.modules.auth.dto.CurrentUserDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class CurrentUserService {
    
    public CurrentUserDto getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated JWT found");
        }

        Map<String, Object> realmAccess =
            jwt.getClaim("realm_access") != null
                ? jwt.getClaim("realm_access")
                : Collections.emptyMap();

        List<String> roles = extractRoles(realmAccess);

        return new CurrentUserDto(
            jwt.getSubject(),
            jwt.getClaimAsString("preferred_username"),
            jwt.getClaimAsString("email"),
            jwt.getClaimAsString("given_name"),
            jwt.getClaimAsString("family_name"),
            realmAccess,
            roles
        );
    }

    @SuppressWarnings("unchecked")
    private List<String> extractRoles(Map<String, Object> realmAccess) {
        Object rolesObject = realmAccess.get("roles");
        if (rolesObject instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return Collections.emptyList();
    }
}
