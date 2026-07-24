package schedule_parc.security;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import schedule_parc.exception.KeycloakProvisioningException;
import schedule_parc.service.KeycloakUserProvisioningService;

@Component
public class KeycloakUserSyncFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(KeycloakUserSyncFilter.class);

    @Autowired
    private KeycloakUserProvisioningService keycloakUserProvisioningService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken) {
            JwtAuthenticationToken authentication =
                    (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
            Jwt jwt = authentication.getToken();
            try {
                keycloakUserProvisioningService.syncUserFromJwt(jwt);
            } catch (KeycloakProvisioningException ex) {
                log.warn("Provisionnement Keycloak échoué: {}", ex.getMessage());
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.getWriter().write(objectMapper.writeValueAsString(
                        java.util.Map.of("message", ex.getMessage())
                ));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
