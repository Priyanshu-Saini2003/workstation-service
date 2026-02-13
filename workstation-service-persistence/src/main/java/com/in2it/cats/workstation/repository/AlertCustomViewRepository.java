package com.in2it.cats.workstation.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.workstation.entity.AlertCustomViewEntity;


public interface AlertCustomViewRepository extends MongoRepository<AlertCustomViewEntity, String>{
	
	Optional<AlertCustomViewEntity> findByName(String name);
   boolean existsByName(String name);
}
