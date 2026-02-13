package com.in2it.cats.workstation.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.workstation.entity.RunbookInstanceEntity;
import com.in2it.cats.workstation.model.RunbookCountDTO;

@Repository
public interface RunbookInstanceRepository extends MongoRepository<RunbookInstanceEntity, String> {

	List<RunbookInstanceEntity> findByRunbookId(String runbookId);

	  @Aggregation(pipeline = {
		        "{ $match: { runbookId: { $in: ?0 } } }",
		        "{ $group: { _id: '$runbookId', count: { $sum: 1 } } }",
		        "{ $project: { _id: 0, runbookId: '$_id', count: 1 } }"
		    })
		    List<RunbookCountDTO> countByRunbookIds(List<String> runbookIds);
	Optional<RunbookInstanceEntity> findTopByRunbookIdOrderByEndTimeDesc(String runbookId);

}
