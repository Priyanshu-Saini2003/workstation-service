package com.in2it.cats.workstation.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataLakeDTO {

    @JsonProperty("data_lake_ids")
    List<String> dataLakeIds;
}
