package com.example.allocation.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record Login(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(max=72) String password){}
