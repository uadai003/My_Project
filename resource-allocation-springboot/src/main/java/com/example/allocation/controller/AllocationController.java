package com.example.allocation.controller;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import java.util.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.web.bind.annotation.*;
@io.swagger.v3.oas.annotations.security.SecurityRequirement(name="bearerAuth")
@RestController @RequestMapping("/api") public class AllocationController {
 final AllocationService s; public AllocationController(AllocationService s){this.s=s;}
 @PostMapping("/allocations") @PreAuthorize("hasRole('USER')") @ResponseStatus(HttpStatus.CREATED) public AllocationView request(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody Request r){return s.request(jwt.getSubject(),r.resourceId());}
 @GetMapping("/allocations/my") @PreAuthorize("hasRole('USER')") public List<AllocationView> mine(@AuthenticationPrincipal Jwt jwt){return s.mine(jwt.getSubject());}
 @GetMapping("/admin/allocations") public List<AllocationView> all(@RequestParam(required=false) String status){return s.all(status);}
 @GetMapping("/admin/allocations/current") public List<AllocationView> current(){return s.all("APPROVED");}
 @PatchMapping("/admin/allocations/{id}/approve") public AllocationView approve(@PathVariable String id,@Valid @RequestBody(required=false) Decision d){return s.decide(id,"APPROVED",d==null?null:d.reason());}
 @PatchMapping("/admin/allocations/{id}/reject") public AllocationView reject(@PathVariable String id,@Valid @RequestBody(required=false) Decision d){return s.decide(id,"REJECTED",d==null?null:d.reason());}
 @PatchMapping("/admin/allocations/{id}/release") public AllocationView release(@PathVariable String id,@Valid @RequestBody(required=false) Decision d){return s.decide(id,"RELEASED",d==null?null:d.reason());}
}

