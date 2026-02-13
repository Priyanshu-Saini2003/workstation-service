package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.HeaderEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;


@Repository
public interface HeaderRepository extends MongoRepository<HeaderEntity, String>{

    Optional<HeaderEntity> findByModuleNameAndTableNameAllIgnoreCase(String moduleName, String tableName);
}
