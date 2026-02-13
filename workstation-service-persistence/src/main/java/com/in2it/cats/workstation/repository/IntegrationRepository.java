package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.IntegrationEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IntegrationRepository extends MongoRepository<IntegrationEntity, String> {
    Optional<IntegrationEntity> findByRef(String ref);

}
