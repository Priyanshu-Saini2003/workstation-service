package com.in2it.cats.workstation.repository;


import com.in2it.cats.workstation.entity.PipelineEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Set;

public interface PipelineRepository extends MongoRepository<PipelineEntity, String> {
    boolean existsByPipelineNameAllIgnoreCase(String pipelineName);

    boolean existsByPipelineId(String pipelineID);

    PipelineEntity findByPipelineId(String pipelineID);

    List<PipelineEntity> findByIndexName(String indexName);

    List<PipelineEntity> findAllByPipelineIdIn(Set<String> pipelineId);
}

