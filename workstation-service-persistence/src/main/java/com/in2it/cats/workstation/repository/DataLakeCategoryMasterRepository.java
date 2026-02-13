package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.DataLakeCategoryMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DataLakeCategoryMasterRepository extends MongoRepository<DataLakeCategoryMaster, String> {
}