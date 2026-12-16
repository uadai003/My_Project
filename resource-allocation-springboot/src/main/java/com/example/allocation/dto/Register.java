package com.example.allocation.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record Register(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=8,max=72) String password){}
