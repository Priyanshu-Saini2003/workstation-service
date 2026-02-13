package com.in2it.cats.workstation.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.workstation.entity.EventQueryEntity;

public interface EventQueryRepository extends MongoRepository<EventQueryEntity,String> {
	boolean existsByName(String name);

}
