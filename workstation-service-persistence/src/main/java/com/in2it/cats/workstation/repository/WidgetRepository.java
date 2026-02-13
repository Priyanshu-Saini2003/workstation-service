package com.in2it.cats.workstation.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.workstation.entity.WidgetEntity;


public interface WidgetRepository extends MongoRepository<WidgetEntity,String> {
  
	Optional<WidgetEntity> findByModuleNameAndKpiName(String moduleName, String kpiName);
}
