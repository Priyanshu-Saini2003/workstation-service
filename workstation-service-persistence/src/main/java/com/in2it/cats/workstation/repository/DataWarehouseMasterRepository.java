package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.DataWarehouseMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DataWarehouseMasterRepository extends MongoRepository<DataWarehouseMaster,String> {
}
