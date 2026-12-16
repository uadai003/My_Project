package com.example.allocation.service;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import java.time.Instant; import java.util.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.ApplicationRunner; import org.springframework.context.annotation.Bean; import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.oauth2.jwt.*; import org.springframework.security.oauth2.jose.jws.MacAlgorithm; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
@org.springframework.stereotype.Service public class AuthService {
 final AccountRepository accounts; final PasswordEncoder passwords; final JwtEncoder encoder;
 public AuthService(AccountRepository a,PasswordEncoder p,JwtEncoder e){accounts=a;passwords=p;encoder=e;}
 public static String normalize(String e){return e.trim().toLowerCase(Locale.ROOT);}
 public static void checkPassword(String p){if(p.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password exceeds 72 bytes");}
 public Map<String,Object> register(Register r){checkPassword(r.password());String e=normalize(r.email());if(accounts.findByEmail(e).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");Account a=accounts.save(new Account(r.name().trim(),e,passwords.encode(r.password()),"USER"));return profile(a);}
 public Map<String,Object> login(Login r){checkPassword(r.password());Account a=accounts.findByEmail(normalize(r.email())).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));if(!passwords.matches(r.password(),a.password))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");Instant now=Instant.now();JwtClaimsSet claims=JwtClaimsSet.builder().issuer("resource-allocation").subject(a.id.toString()).issuedAt(now).expiresAt(now.plusSeconds(3600)).claim("role",a.role).build();String token=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();return Map.of("token",token,"tokenType","Bearer","expiresIn",3600,"user",profile(a));}
 public Map<String,Object> me(Jwt jwt){return profile(accounts.findById(jwt.getSubject()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED)));}
 static Map<String,Object> profile(Account a){return Map.of("id",a.id,"name",a.name,"email",a.email,"role",a.role);}
}



