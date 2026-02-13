package com.in2it.cats.workstation.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "MASTER_HEADER")
public class HeaderEntity {

    @Id
    private String id;

    private String tableName;

    private String moduleName;

    private List<HeaderInfo> headerList;


}