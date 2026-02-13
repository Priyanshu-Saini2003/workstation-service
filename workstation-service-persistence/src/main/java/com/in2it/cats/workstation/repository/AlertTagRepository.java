package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.AlertTagEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AlertTagRepository extends MongoRepository<AlertTagEntity,String> {

    List<AlertTagEntity> findByNameIn(List<String> names);

    Page<AlertTagEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
