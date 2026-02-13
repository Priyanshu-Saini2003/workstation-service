package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.AlertDefinitionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AlertDefinitionRepository extends MongoRepository<AlertDefinitionEntity,String> {
    Optional<AlertDefinitionEntity> findByAlertName(String alertName);
}
