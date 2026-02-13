package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.SubDomainEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface SubDomainRepository extends MongoRepository<SubDomainEntity, String> {
    List<SubDomainEntity> findAllByDomainId(String domainId);
    List<SubDomainEntity> findAllByIdIn(Set<String> subDomainIds);
    Set<SubDomainEntity> findByDomainIdIn(Set<String> domainIds);
}
