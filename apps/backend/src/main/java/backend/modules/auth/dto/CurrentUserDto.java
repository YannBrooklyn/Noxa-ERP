package backend.modules.auth.dto;

import java.util.Map;
import java.util.List;

public record CurrentUserDto (
    String subject,
    String username,
    String email,
    String firstName,
    String lastName,
    Map<String, Object> realmAccess,
    List<String> roles
) {}
