package com.in2it.cats.workstation.repository;

import com.in2it.cats.workstation.entity.CustomViewEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CustomViewRespository extends MongoRepository<CustomViewEntity,String> {

    boolean existsByViewName(String viewName);
}
