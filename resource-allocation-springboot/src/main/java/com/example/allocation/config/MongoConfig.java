package com.example.allocation.config;
import org.springframework.context.annotation.*;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.beans.factory.InitializingBean;
import com.example.allocation.model.*;
@Configuration
public class MongoConfig {
 @Bean MongoTransactionManager transactionManager(MongoDatabaseFactory factory){return new MongoTransactionManager(factory);}
 @Bean InitializingBean mongoIndexes(MongoTemplate mongo){return ()->{
  for(Class<?> type:new Class<?>[]{Account.class,Resource.class,Allocation.class}) if(!mongo.collectionExists(type)) mongo.createCollection(type);
  mongo.indexOps(Account.class).ensureIndex(new Index().on("email",Direction.ASC).unique().named("unique_email"));
  mongo.indexOps(Allocation.class).ensureIndex(new Index().on("resourceId",Direction.ASC).unique().partial(PartialIndexFilter.of(Criteria.where("status").is("APPROVED"))).named("one_approved_per_resource"));
  mongo.indexOps(Allocation.class).ensureIndex(new Index().on("userId",Direction.ASC).on("resourceId",Direction.ASC).unique().partial(PartialIndexFilter.of(Criteria.where("status").is("PENDING"))).named("one_pending_per_user_resource"));
 };}
}
