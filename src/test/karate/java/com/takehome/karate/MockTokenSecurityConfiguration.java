package com.takehome.karate;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Instant;
import java.util.Set;

@Configuration
@Profile("karate")
class MockTokenSecurityConfiguration {
    private static final Set<String> TEST_SUBJECTS = Set.of("worker-one", "worker-two");

    @Bean
    JwtDecoder testJwtDecoder() {
        return token -> {
            if (!TEST_SUBJECTS.contains(token)) {
                throw new JwtException("Unknown test token");
            }
            Instant now = Instant.now();
            return Jwt.withTokenValue(token)
                    .header("alg", "none")
                    .subject(token)
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(300))
                    .build();
        };
    }

    @Bean
    SecurityFilterChain testSecurity(HttpSecurity http, JwtDecoder testJwtDecoder) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(testJwtDecoder)))
                .build();
    }
}
