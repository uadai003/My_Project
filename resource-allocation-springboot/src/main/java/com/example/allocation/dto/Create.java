package com.example.allocation.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record Create(@NotBlank @Size(max=120) String name,@NotNull @Size(max=1000) String description){}
