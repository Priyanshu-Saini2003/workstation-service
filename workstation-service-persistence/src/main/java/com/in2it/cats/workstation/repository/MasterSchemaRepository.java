package com.in2it.cats.workstation.repository;

import java.util.List;
import java.util.Optional;

import com.in2it.cats.workstation.entity.MasterSchemaEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface MasterSchemaRepository extends MongoRepository<MasterSchemaEntity, String>{

    Optional<MasterSchemaEntity> findByFriendlyName(String friendlyName);

    List<MasterSchemaEntity> findByFriendlyNameIn(List<String> friendlyName);

    List<MasterSchemaEntity> findByFriendlyNameNotIn(List<String> friendlyNames);

}
