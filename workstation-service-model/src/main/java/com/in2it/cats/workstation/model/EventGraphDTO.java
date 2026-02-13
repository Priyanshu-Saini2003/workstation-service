package com.in2it.cats.workstation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventGraphDTO {

    private long timestamp;
    private long critical;
    private long high;
    private long medium;
    private long low;
}