package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.WorkStationSearchQueryEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WorkStationRepository extends MongoRepository<WorkStationSearchQueryEntity,String> {
}
