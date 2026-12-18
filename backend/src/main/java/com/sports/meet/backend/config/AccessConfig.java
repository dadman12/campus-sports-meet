package com.sports.meet.backend.config;

import java.time.Instant;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sports.meet.backend.entity.User;

@Configuration
public class AccessConfig {
    public static final Pbkdf2PasswordEncoder PASSWORDS =
        new Pbkdf2PasswordEncoder("", 16, 600000,
            Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256);

    @Bean SecretKey signingKey() throws Exception {
        var gen = KeyGenerator.getInstance("HmacSHA256");
        gen.init(256);
        return gen.generateKey();
    }

    @Bean JwtDecoder decoder(SecretKey key) {
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean JwtEncoder encoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    public static String issue(JwtEncoder encoder, User user) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(user.getId().toString())
            .issuedAt(now).expiresAt(now.plusSeconds(3600))
            .claim("scope", user.getRole()).build();
        return encoder.encode(JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    public static Long currentId() {
        return Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getName());
    }

    @Bean SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http.cors(org.springframework.security.config.Customizer.withDefaults()).csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST,"/api/auth/login","/api/auth/register").permitAll()
                .requestMatchers("/api/auth/logout","/api/user/profile","/api/user/change-password","/api/ai/chat").authenticated()
                .requestMatchers(HttpMethod.GET,"/api/events/**","/api/sports-meets/**",
                    "/api/user/events","/api/user/sports-meets","/api/user/results",
                    "/api/admin/event-types/active","/api/admin/sports-meets/list").authenticated()
                .requestMatchers("/api/user/judge/**","/api/user/results","/api/user/results/*").hasAuthority("SCOPE_judge")
                .requestMatchers("/api/user/registrations","/api/user/registrations/*").hasAuthority("SCOPE_athlete")
                .requestMatchers(HttpMethod.GET,"/api/registrations/user/*","/api/registrations/event/*/count/approved",
                    "/api/registrations/check/*/*").hasAnyAuthority("SCOPE_athlete","SCOPE_admin")
                .requestMatchers(HttpMethod.POST,"/api/registrations").hasAnyAuthority("SCOPE_athlete","SCOPE_admin")
                .requestMatchers(HttpMethod.DELETE,"/api/registrations/*").hasAnyAuthority("SCOPE_athlete","SCOPE_admin")
                .requestMatchers("/api/**").hasAuthority("SCOPE_admin")
                .anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.jwt(org.springframework.security.config.Customizer.withDefaults()))
            .build();
    }

    public static boolean has(String role) {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities()
            .stream().anyMatch(a -> a.getAuthority().equals("SCOPE_" + role));
    }
}
