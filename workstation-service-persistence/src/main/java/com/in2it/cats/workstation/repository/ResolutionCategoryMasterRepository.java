package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.ProtocolEntity;
import com.in2it.cats.workstation.entity.ResolutionCategoryMasterEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ResolutionCategoryMasterRepository extends MongoRepository<ResolutionCategoryMasterEntity, String> {
}
