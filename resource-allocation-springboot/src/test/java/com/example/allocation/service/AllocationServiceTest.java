package com.example.allocation.service;
import com.example.allocation.model.Resource;
import com.example.allocation.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class AllocationServiceTest {
 @Test void allocatedResourceRejectsNewRequest(){
 var r=mock(ResourceRepository.class);var a=mock(AllocationRepository.class);var m=mock(MongoTemplate.class);
 when(m.findAndModify(any(),any(),any(),eq(Resource.class))).thenReturn(new Resource("Laptop","Test"));
 when(a.existsByResourceIdAndStatus("r1","APPROVED")).thenReturn(true);
 assertEquals(409,assertThrows(ResponseStatusException.class,()->new AllocationService(r,a,m).request("u1","r1")).getStatusCode().value());verify(a,never()).save(any());
 }
 @Test void missingResourceReturns404(){
 var r=mock(ResourceRepository.class);var a=mock(AllocationRepository.class);var m=mock(MongoTemplate.class);
 assertEquals(404,assertThrows(ResponseStatusException.class,()->new AllocationService(r,a,m).request("u1","r1")).getStatusCode().value());
 }
}
