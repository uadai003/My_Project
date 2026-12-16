package com.example.allocation.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record Request(@NotBlank String resourceId){}
