package com.example.allocation.model;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import org.springframework.data.annotation.Id; import org.springframework.data.mongodb.core.mapping.Document;
@Document("accounts") public class Account {
 @Id public String id;
 public String name;
 public String email;
 public String password;
 public String role;
 protected Account(){} public Account(String n,String e,String p,String r){name=n;email=e;password=p;role=r;}
}


