package backend.modules.auth.controller;

import org.springframework.web.bind.annotation.RestController;
import backend.modules.auth.dto.CurrentUserDto;
import backend.modules.auth.service.CurrentUserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class MeController {

    private static final Logger log = LoggerFactory.getLogger(MeController.class);

    
    private final CurrentUserService currentUserService;

    public MeController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping("/api/me")
    public CurrentUserDto me(Authentication authentication) {
        log.info("GET /api/me hit - auth={}", authentication);
        return currentUserService.getCurrentUser(authentication);
    }

    @GetMapping("/api/public")
    public String publicEndPoint() {
        return "public ok";
    }
}
