package com.example.allocation.controller;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import java.util.Map; import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") public class AuthController {
 private final AuthService service;
 public AuthController(AuthService service){this.service=service;}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> register(@Valid @RequestBody Register request){return service.register(request);}
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login request){return service.login(request);}
 @GetMapping("/me") public Map<String,Object> me(@AuthenticationPrincipal Jwt jwt){return service.me(jwt);}
}

