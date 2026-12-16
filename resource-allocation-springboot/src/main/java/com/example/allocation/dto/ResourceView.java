package com.example.allocation.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record ResourceView(String id,String name,String description,boolean active,boolean available){}
