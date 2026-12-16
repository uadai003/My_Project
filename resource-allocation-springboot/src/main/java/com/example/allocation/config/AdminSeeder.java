package com.example.allocation.config;
import com.example.allocation.model.*; import com.example.allocation.repository.*; import static com.example.allocation.service.AuthService.*;
import org.springframework.context.annotation.*; import org.springframework.boot.ApplicationRunner; import org.springframework.beans.factory.annotation.Value; import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class AdminSeeder {
 private final AccountRepository accounts; private final PasswordEncoder passwords;
 public AdminSeeder(AccountRepository accounts, PasswordEncoder passwords){this.accounts=accounts;this.passwords=passwords;}
 @Bean ApplicationRunner seed(@Value("${app.admin.email}") String email,@Value("${app.admin.password}") String password){return args->{if(email.isBlank()||password.length()<12)throw new IllegalArgumentException("Set admin email and password (12+ characters)");checkPassword(password);String e=normalize(email);var existing=accounts.findByEmail(e);if(existing.isEmpty())accounts.save(new Account("Administrator",e,passwords.encode(password),"ADMIN"));else if(!existing.get().role.equals("ADMIN"))throw new IllegalStateException("Admin email belongs to a USER");};}
}
