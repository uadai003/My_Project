package com.example.allocation.model;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import org.springframework.data.annotation.Id; import org.springframework.data.mongodb.core.mapping.Document; import java.time.Instant;
@Document("allocations") public class Allocation {
 @Id public String id;
 public String userId;
 public String resourceId;
 public String status="PENDING";
 public Instant createdAt=Instant.now();
 public Instant decidedAt;
 public String reason;
 protected Allocation(){} public Allocation(String u,String r){userId=u;resourceId=r;}
 public void decide(String s,String why){status=s;reason=why;decidedAt=Instant.now();}
}


