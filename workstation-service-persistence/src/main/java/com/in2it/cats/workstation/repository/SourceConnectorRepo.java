package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.SourceConnector;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;


@Repository
public interface SourceConnectorRepo extends MongoRepository<SourceConnector, String> {

    SourceConnector findByConnectionID(String connectionId);
    List<SourceConnector> findAllByConnectionIDIn(Set<String> connectionIds);
}