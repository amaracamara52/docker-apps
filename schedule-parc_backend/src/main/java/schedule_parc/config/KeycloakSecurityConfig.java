package schedule_parc.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import schedule_parc.security.KeycloakRealmRoleConverter;

@Configuration
public class KeycloakSecurityConfig {

    @Autowired
    private KeycloakProperties keycloakProperties;

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter(keycloakProperties));
        converter.setPrincipalClaimName("email");
        return converter;
    }
}
