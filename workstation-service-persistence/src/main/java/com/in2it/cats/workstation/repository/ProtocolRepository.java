package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.ProtocolEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ProtocolRepository extends MongoRepository<ProtocolEntity, String>{

	List<ProtocolEntity> findByProcessingTypeId(String processingType);

    List<ProtocolEntity> findAllByIdIn(Set<String> protocolIds);
}
