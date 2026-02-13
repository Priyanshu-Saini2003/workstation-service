package com.in2it.cats.workstation.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.workstation.entity.EventClassificationEntity;

public interface EventClassificationRepository extends MongoRepository<EventClassificationEntity,String> {

    Optional<EventClassificationEntity> findByEventClassificationId(String eventClassificationId);

}