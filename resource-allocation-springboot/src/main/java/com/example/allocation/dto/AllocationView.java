package com.example.allocation.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record AllocationView(String id,String userId,String resourceId,String status,Instant createdAt,Instant decidedAt,String reason){}
