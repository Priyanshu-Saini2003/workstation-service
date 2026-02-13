package com.in2it.cats.workstation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountDocumentsRequestDTO {

    private Set<String> aliases;
    private Set<String> domains;
    private long fromMillis;
    private long toMillis;
    private String alertStatus;
    private String ticketId;
    private String currentDomain;
}
