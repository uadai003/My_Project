package com.example.allocation.controller;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import java.util.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.web.bind.annotation.*;
@io.swagger.v3.oas.annotations.security.SecurityRequirement(name="bearerAuth")
@RestController @RequestMapping("/api") public class ResourceController {
 final AllocationService s; public ResourceController(AllocationService s){this.s=s;}
 @GetMapping("/resources") @PreAuthorize("hasAnyRole('USER','ADMIN')") public List<ResourceView> resources(){return s.list(true);}
 @GetMapping("/admin/resources") public List<ResourceView> allResources(){return s.list(false);}
 @PostMapping("/admin/resources") @ResponseStatus(HttpStatus.CREATED) public ResourceView create(@Valid @RequestBody Create r){return s.create(r.name(),r.description());}
 @PutMapping("/admin/resources/{id}") public ResourceView update(@PathVariable String id,@Valid @RequestBody Update r){return s.update(id,r.name(),r.description(),r.active());}
 @DeleteMapping("/admin/resources/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){s.deactivate(id);}
}

