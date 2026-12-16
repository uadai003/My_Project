package com.example.allocation.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record Decision(@Size(max=1000) String reason){}
