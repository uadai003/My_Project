package com.example.allocation.repository;
import com.example.allocation.model.Allocation;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface AllocationRepository extends MongoRepository<Allocation,String>{
 boolean existsByResourceIdAndStatus(String id,String status);
 boolean existsByUserIdAndResourceIdAndStatus(String u,String r,String s);
 List<Allocation> findByUserIdOrderByCreatedAtDesc(String id);
 List<Allocation> findByStatus(String status);
 List<Allocation> findByResourceIdAndStatus(String id,String status);
}
