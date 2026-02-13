package com.in2it.cats.workstation.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TimeWindowDTO {
    long from;
    long to;
}
