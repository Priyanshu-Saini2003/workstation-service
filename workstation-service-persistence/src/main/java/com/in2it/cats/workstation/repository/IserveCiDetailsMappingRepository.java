package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.IserveCiDetailsMappingEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IserveCiDetailsMappingRepository extends MongoRepository<IserveCiDetailsMappingEntity, String> {

    Optional<IserveCiDetailsMappingEntity> findFirstBy();


}
