package schedule_parc.config;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
public class MultiIssuerJwtDecoderConfig {

    @Value("${keycloak.jwt.issuer-uris:}")
    private String issuerUris;

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    @Bean
    @Primary
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        List<String> issuers = Arrays.stream(issuerUris.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        OAuth2TokenValidator<Jwt> validator;
        if (issuers.isEmpty()) {
            validator = new JwtTimestampValidator();
        } else if (issuers.size() == 1) {
            validator = new DelegatingOAuth2TokenValidator<>(
                    new JwtTimestampValidator(),
                    issuerValidator(issuers)
            );
        } else {
            validator = new DelegatingOAuth2TokenValidator<>(
                    new JwtTimestampValidator(),
                    issuerValidator(issuers)
            );
        }
        decoder.setJwtValidator(validator);
        return decoder;
    }

    private OAuth2TokenValidator<Jwt> issuerValidator(List<String> allowedIssuers) {
        return token -> {
            String iss = token.getIssuer().toString();
            if (allowedIssuers.contains(iss)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Unexpected JWT issuer: " + iss, null)
            );
        };
    }
}
