package com.example.allocation.service;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import java.util.*; import java.time.Instant; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.http.HttpStatus; import org.springframework.web.server.ResponseStatusException;
@Service public class AllocationService {
 final ResourceRepository resources; final AllocationRepository allocations;
 final org.springframework.data.mongodb.core.MongoTemplate mongo;
 AllocationService(ResourceRepository r,AllocationRepository a,org.springframework.data.mongodb.core.MongoTemplate mongo){resources=r;allocations=a;this.mongo=mongo;}
 ResourceView view(Resource r,Set<String> busy){return new ResourceView(r.id,r.name,r.description,r.active,r.active&&!busy.contains(r.id));}
 AllocationView view(Allocation a){return new AllocationView(a.id,a.userId,a.resourceId,a.status,a.createdAt,a.decidedAt,a.reason);}
 static ResponseStatusException conflict(String m){return new ResponseStatusException(HttpStatus.CONFLICT,m);}
 static ResponseStatusException missing(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found");}
 Resource lock(String id){var q=org.springframework.data.mongodb.core.query.Query.query(org.springframework.data.mongodb.core.query.Criteria.where("id").is(id));
 Resource r=mongo.findAndModify(q,new org.springframework.data.mongodb.core.query.Update().inc("revision",1),org.springframework.data.mongodb.core.FindAndModifyOptions.options().returnNew(true),Resource.class);
 if(r==null)throw missing();return r;}
 boolean busy(String id){return allocations.existsByResourceIdAndStatus(id,"APPROVED");}
 @Transactional(readOnly=true) public List<ResourceView> list(boolean availableOnly){Set<String> busy=new HashSet<>();allocations.findByStatus("APPROVED").forEach(a->busy.add(a.resourceId));return resources.findAll().stream().map(r->view(r,busy)).filter(r->!availableOnly||r.available()).toList();}
 @Transactional public ResourceView create(String n,String d){Resource r=resources.save(new Resource(n,d));return view(r,Set.of());}
 @Transactional public ResourceView update(String id,String n,String d,boolean active){Resource r=lock(id);boolean b=busy(id);if(!active&&b)throw conflict("Release allocation before deactivating resource");r.name=n;r.description=d;r.active=active;resources.save(r);if(!active)rejectPending(id,"Resource deactivated");return view(r,b?Set.of(id):Set.of());}
 @Transactional public void deactivate(String id){Resource r=lock(id);if(busy(id))throw conflict("Release allocation before deactivating resource");r.active=false;resources.save(r);rejectPending(id,"Resource deactivated");}
 void rejectPending(String id,String reason){var pending=allocations.findByResourceIdAndStatus(id,"PENDING");pending.forEach(a->a.decide("REJECTED",reason));allocations.saveAll(pending);}
 @Transactional public AllocationView request(String user,String id){Resource r=lock(id);if(!r.active||busy(id))throw conflict("Resource unavailable or already allocated");if(allocations.existsByUserIdAndResourceIdAndStatus(user,id,"PENDING"))throw conflict("Pending request already exists");return view(allocations.save(new Allocation(user,id)));}
 @Transactional public AllocationView decide(String id,String action,String reason){String rid=allocations.findById(id).orElseThrow(AllocationService::missing).resourceId;Resource r=lock(rid);Allocation a=allocations.findById(id).orElseThrow(AllocationService::missing);if(action.equals("RELEASED")){if(!a.status.equals("APPROVED"))throw conflict("Only approved allocations can be released");a.decide(action,reason);return view(allocations.save(a));}if(!a.status.equals("PENDING"))throw conflict("Request already decided");if(action.equals("APPROVED")&&(!r.active||busy(rid)))throw conflict("Resource unavailable or already allocated");a.decide(action,reason);allocations.save(a);if(action.equals("APPROVED"))rejectPending(rid,"Resource allocated to another user");return view(a);}
 @Transactional(readOnly=true) public List<AllocationView> mine(String user){return allocations.findByUserIdOrderByCreatedAtDesc(user).stream().map(this::view).toList();}
 @Transactional(readOnly=true) public List<AllocationView> all(String status){return (status==null?allocations.findAll():allocations.findByStatus(status)).stream().map(this::view).toList();}
}



