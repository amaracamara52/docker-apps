package schedule_parc.service;

import org.springframework.security.oauth2.jwt.Jwt;

import schedule_parc.domain.Utilisateur;

public interface KeycloakUserProvisioningService {

    Utilisateur syncUserFromJwt(Jwt jwt);
}
