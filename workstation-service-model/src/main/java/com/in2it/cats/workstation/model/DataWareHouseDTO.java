package com.in2it.cats.workstation.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataWareHouseDTO {

    @JsonProperty("data_warehouse_id")
    List<String> dataWareHouseIds;
}
