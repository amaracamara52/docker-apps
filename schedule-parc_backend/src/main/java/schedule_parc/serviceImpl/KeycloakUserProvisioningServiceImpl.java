package schedule_parc.serviceImpl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import schedule_parc.config.KeycloakProperties;
import schedule_parc.domain.Utilisateur;
import schedule_parc.enume.EnumRole;
import schedule_parc.exception.KeycloakProvisioningException;
import schedule_parc.repository.UtilisateurRepository;
import schedule_parc.service.KeycloakUserProvisioningService;
import schedule_parc.service.LivreurDeclarantService;

@Service
public class KeycloakUserProvisioningServiceImpl implements KeycloakUserProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(KeycloakUserProvisioningServiceImpl.class);

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private KeycloakProperties keycloakProperties;

    @Autowired
    private LivreurDeclarantService livreurDeclarantService;

    @Override
    @Transactional
    public Utilisateur syncUserFromJwt(Jwt jwt) {
        String keycloakId = jwt.getSubject();
        String email = firstNonBlank(
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("preferred_username")
        );
        String username = firstNonBlank(
                jwt.getClaimAsString("preferred_username"),
                email,
                keycloakId
        );
        String nom = firstNonBlank(jwt.getClaimAsString("family_name"), "");
        String prenom = firstNonBlank(jwt.getClaimAsString("given_name"), "");
        String telephone = firstNonBlank(
                jwt.getClaimAsString("phone_number"),
                jwt.getClaimAsString("telephone"),
                username
        );
        String codeDeclarant = extractCodeDeclarant(jwt);
        List<EnumRole> roles = extractRoles(jwt);

        if (email == null || email.trim().isEmpty()) {
            throw new KeycloakProvisioningException("Le token Keycloak ne contient pas d'email");
        }

        Optional<Utilisateur> existingUser = utilisateurRepository.findByKeycloakId(keycloakId);
        if (existingUser.isEmpty()) {
            existingUser = utilisateurRepository.findByEmailOrPhone(email);
        }

        boolean firstConnection = existingUser.isEmpty();
        Utilisateur utilisateur;

        if (firstConnection) {
            log.info("Première connexion Keycloak pour: {}", email);
            utilisateur = new Utilisateur();
            utilisateur.setKeycloakId(keycloakId);
            utilisateur.setEmail(email);
            utilisateur.setUsername(username);
            utilisateur.setNom(nom);
            utilisateur.setPrenom(prenom);
            utilisateur.setTelephone(telephone);
            utilisateur.setRoles(roles.isEmpty() ? List.of(EnumRole.LIVREUR) : roles);
            utilisateur.setNonExpired(true);
            utilisateur.setNonLocked(true);
            utilisateur.setEnabled(true);
            utilisateur = utilisateurRepository.save(utilisateur);
            log.info("Compte activé à la première connexion pour: {}", email);
        } else {
            utilisateur = existingUser.get();
            utilisateur.setKeycloakId(keycloakId);
            utilisateur.setEmail(email);
            utilisateur.setUsername(username);
            if (nom != null && !nom.isEmpty()) {
                utilisateur.setNom(nom);
            }
            if (prenom != null && !prenom.isEmpty()) {
                utilisateur.setPrenom(prenom);
            }
            if (telephone != null && !telephone.isEmpty()) {
                utilisateur.setTelephone(telephone);
            }
            if (!roles.isEmpty()) {
                utilisateur.setRoles(roles);
            }
            if (!utilisateur.isEnabled()) {
                utilisateur.setEnabled(true);
                log.info("Compte réactivé à la connexion Keycloak pour: {}", email);
            }
            utilisateur = utilisateurRepository.save(utilisateur);
        }

        if (utilisateur.getRoles().contains(EnumRole.LIVREUR)) {
            if (codeDeclarant == null || codeDeclarant.trim().isEmpty()) {
                throw new KeycloakProvisioningException(
                        "L'attribut Keycloak '" + keycloakProperties.getCodeDeclarantClaim()
                                + "' est requis pour le rôle LIVREUR");
            }
            if (firstConnection
                    || utilisateur.getCodeDeclarant() == null
                    || !codeDeclarant.equals(utilisateur.getCodeDeclarant())) {
                log.info("Traitement LIVREUR - association code_declarant: {}", codeDeclarant);
                livreurDeclarantService.associateDeclarant(utilisateur, codeDeclarant, telephone);
            }
        }

        return utilisateurRepository.findByUuid(utilisateur.getUuid()).orElse(utilisateur);
    }

    private String extractCodeDeclarant(Jwt jwt) {
        String claimName = keycloakProperties.getCodeDeclarantClaim();
        String codeDeclarant = firstNonBlank(
                jwt.getClaimAsString(claimName),
                jwt.getClaimAsString("codeDeclarant"),
                jwt.getClaimAsString("code_declarant")
        );
        return codeDeclarant != null ? codeDeclarant.trim() : null;
    }

    @SuppressWarnings("unchecked")
    private List<EnumRole> extractRoles(Jwt jwt) {
        List<String> roleNames = new ArrayList<>();

        Object realmAccess = jwt.getClaim("realm_access");
        if (realmAccess instanceof java.util.Map) {
            Object roles = ((java.util.Map<String, Object>) realmAccess).get("roles");
            if (roles instanceof Collection) {
                roleNames.addAll((Collection<String>) roles);
            }
        }

        Object resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess instanceof java.util.Map) {
            Object clientAccess = ((java.util.Map<String, Object>) resourceAccess)
                    .get(keycloakProperties.getClientId());
            if (clientAccess instanceof java.util.Map) {
                Object clientRoles = ((java.util.Map<String, Object>) clientAccess).get("roles");
                if (clientRoles instanceof Collection) {
                    roleNames.addAll((Collection<String>) clientRoles);
                }
            }
        }

        return roleNames.stream()
                .map(String::toUpperCase)
                .distinct()
                .map(this::toEnumRole)
                .filter(role -> role != null)
                .collect(Collectors.toList());
    }

    private EnumRole toEnumRole(String roleName) {
        try {
            return EnumRole.valueOf(roleName.toUpperCase());
        } catch (IllegalArgumentException ex) {
            log.debug("Rôle Keycloak ignoré: {}", roleName);
            return null;
        }
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }
}
