package um.tesoreria.guarani.configuration.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.beans.factory.annotation.Value;

/**
 * Resource Server del módulo Guaraní.
 *
 * <p>Valida el JWT RS256 emitido por core contra su JWKS y exige identidad en
 * todos los endpoints del módulo. La autorización fina se hace por método con
 * {@code @PreAuthorize} y {@link PermisoEvaluator} (permisos cacheados desde
 * {@code permisoEfectivo}).</p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/actuator/**").authenticated()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").authenticated()
                        .requestMatchers("/api/tesoreria/guarani/**").authenticated()
                        .anyRequest().permitAll())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${app.security.jwk-set-uri:http://tesoreria-core-service:8092/api/tesoreria/core/auth/jwks}")
            String jwkSetUri,
            @Value("${app.security.issuer:tesoreria-core}") String issuer,
            @Value("${app.security.audiences:tesoreria,tesoreria-guarani-service}") String audiences) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        var audienceValidator = new org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                new AudienceValidator(audiences));
        decoder.setJwtValidator(audienceValidator);
        return decoder;
    }

    public static class AudienceValidator implements org.springframework.security.oauth2.core.OAuth2TokenValidator<org.springframework.security.oauth2.jwt.Jwt> {
        private final java.util.List<String> allowed;

        public AudienceValidator(String audiences) {
            this.allowed = java.util.List.of(audiences.split(",")).stream()
                    .map(String::trim)
                    .filter(a -> !a.isEmpty())
                    .toList();
        }

        @Override
        public org.springframework.security.oauth2.core.OAuth2TokenValidatorResult validate(
                org.springframework.security.oauth2.jwt.Jwt token) {
            java.util.List<String> tokenAudiences = token.getAudience();
            if (tokenAudiences != null && tokenAudiences.stream().anyMatch(allowed::contains)) {
                return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.success();
            }
            return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.failure(
                    new org.springframework.security.oauth2.core.OAuth2Error(
                            "invalid_token", "La audiencia del token no es válida", null));
        }
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            java.util.List<org.springframework.security.core.GrantedAuthority> result = new java.util.ArrayList<>();
            java.util.List<String> roles = jwt.getClaimAsStringList("roles");
            if (roles != null) {
                roles.forEach(role -> result.add(
                        new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role)));
            }
            java.util.List<String> authorities = jwt.getClaimAsStringList("authorities");
            if (authorities != null) {
                authorities.forEach(authority -> result.add(
                        new org.springframework.security.core.authority.SimpleGrantedAuthority(authority)));
            }
            return result;
        });
        return converter;
    }
}
