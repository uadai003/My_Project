package com.example.allocation.security;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import java.util.*; import java.nio.charset.StandardCharsets; import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; import org.springframework.security.config.http.SessionCreationPolicy; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.oauth2.jwt.*; import org.springframework.security.oauth2.jose.jws.MacAlgorithm; import org.springframework.security.oauth2.server.resource.authentication.*; import org.springframework.security.web.SecurityFilterChain; import org.springframework.web.cors.*; import com.nimbusds.jose.jwk.source.ImmutableSecret;
@Configuration @EnableMethodSecurity public class SecurityConfig {
 @Bean SecretKeySpec key(@Value("${app.jwt.secret}") String secret){byte[] b=secret.getBytes(StandardCharsets.UTF_8);if(b.length<32)throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes");return new SecretKeySpec(b,"HmacSHA256");}
 @Bean JwtEncoder encoder(SecretKeySpec key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
 @Bean JwtDecoder decoder(SecretKeySpec key){NimbusJwtDecoder d=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();d.setJwtValidator(JwtValidators.createDefaultWithIssuer("resource-allocation"));return d;}
 @Bean PasswordEncoder passwords(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain security(HttpSecurity h) throws Exception {JwtGrantedAuthoritiesConverter g=new JwtGrantedAuthoritiesConverter();g.setAuthoritiesClaimName("role");g.setAuthorityPrefix("ROLE_");JwtAuthenticationConverter c=new JwtAuthenticationConverter();c.setJwtGrantedAuthoritiesConverter(g);return h.csrf(x->x.disable()).cors(x->{}).sessionManagement(x->x.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(x->x.requestMatchers(org.springframework.http.HttpMethod.POST,"/api/auth/register","/api/auth/login").permitAll().requestMatchers(org.springframework.http.HttpMethod.GET,"/actuator/health").permitAll().requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll().requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().authenticated()).oauth2ResourceServer(x->x.jwt(j->j.jwtAuthenticationConverter(c))).build();}
 @Bean CorsConfigurationSource cors(@Value("${app.cors.origin}") String origin){CorsConfiguration c=new CorsConfiguration();c.setAllowedOrigins(List.of(origin));c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Authorization","Content-Type"));UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/**",c);return s;}
}

