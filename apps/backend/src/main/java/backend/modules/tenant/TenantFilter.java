package backend.modules.tenant;

import backend.modules.memberships.Membership;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TenantFilter extends OncePerRequestFilter {

    private final TenantAccessService tenantAccessService;

    public TenantFilter(TenantAccessService tenantAccessService) {
        this.tenantAccessService = tenantAccessService;
    }

    @Override
    protected void doFilterInternal (
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {

        String tenantHeader = request.getHeader("X-Tenant-Id");
        
        try {
            if (tenantHeader != null && !tenantHeader.isBlank()) {
                Long tenantId = Long.valueOf(tenantHeader);

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                Membership membership = tenantAccessService.verifyMembership(authentication, tenantId);

                TenantContext.setTenantId(membership.getOrganization().getId());
            }

            filterChain.doFilter(request, response);
        } catch (NumberFormatException e) {
            writeForbidden(response, "Invalid X-Tenant-Id");
        } catch (IllegalStateException e) {
            writeForbidden(response, e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }

    private void writeForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus((HttpServletResponse.SC_FORBIDDEN));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("""
                {"error": "FORBIDDEN","message":"%s"}
                """.formatted(message));
    }
}
