package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.WarehouseIndexSet;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface WarehouseIndexSetRepository extends MongoRepository<WarehouseIndexSet, String> {

    @Query("{ 'warehouseId': { $in: ?0 } }")
    List<WarehouseIndexSet> findAllByWarehouseId(List<String> warehouseIds);

    @Query("{ 'index_name.alias': ?0 }")
    List<WarehouseIndexSet> getbyAlias(String indexPattern);
}
