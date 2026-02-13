package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.MappingOfIndexEntity;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;


public interface MappingOfIndexRepository extends MongoRepository<MappingOfIndexEntity, String> {

    List<MappingOfIndexEntity> findByDataLakeIdInAndIsDeleted(List<String> dataLakeId, boolean deleted);

    @Aggregation(pipeline = {
            "{ $match: { isDeleted: false } }",
            "{ $unwind: '$mapping_index_connection_info' }",
            "{ $project: { _id: 0, friendlyName: '$mapping_index_connection_info.friendlyName' } }"
    })
    List<String> findAllFriendlyNames();


//    @Query("{ 'index_and_saved_index_mapping.?0': { $exists: true } }")
//    Optional<MappingOfIndexEntity> findByIndexAndSavedIndexMappingKey(String key);
}
