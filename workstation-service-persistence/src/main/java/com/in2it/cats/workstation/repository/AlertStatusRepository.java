package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.AlertStatusMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AlertStatusRepository extends MongoRepository<AlertStatusMaster, String> {
}
