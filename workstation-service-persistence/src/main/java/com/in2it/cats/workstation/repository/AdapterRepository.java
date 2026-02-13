package com.in2it.cats.workstation.repository;


import com.in2it.cats.workstation.entity.DomainEntity;
import com.in2it.cats.workstation.entity.TenantAdapterEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface AdapterRepository extends MongoRepository<TenantAdapterEntity, String> {
    Optional<TenantAdapterEntity> findByAdapterName(String adapterName);

    List<TenantAdapterEntity> findByDomain(DomainEntity domain);

    List<TenantAdapterEntity> findAllByIdIn(Set<String> adapterIds);
}
