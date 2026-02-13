package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.DomainEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DomainRepository extends MongoRepository<DomainEntity,String> {

    DomainEntity findByName(String domainName);
    List<DomainEntity> findByNameIgnoreCaseNot(String name);
}
