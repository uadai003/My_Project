package com.example.allocation.repository;
import com.example.allocation.model.Resource;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface ResourceRepository extends MongoRepository<Resource,String>{}
