package com.example.allocation.model;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import org.springframework.data.annotation.Id; import org.springframework.data.mongodb.core.mapping.Document;
@Document("resources") public class Resource {
 @Id public String id;
 public String name;
 public String description;
 public boolean active=true;
 public long revision=0;
 protected Resource(){} public Resource(String n,String d){name=n;description=d;}
}


