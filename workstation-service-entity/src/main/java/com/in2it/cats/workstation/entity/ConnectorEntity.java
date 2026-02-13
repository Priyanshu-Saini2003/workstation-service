package com.in2it.cats.workstation.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.List;

@Data
@Document(collection = "MASTER_CONNECTOR")
public class ConnectorEntity implements Serializable {

    @Id
    private String id;
    private String connectorName;
    private String protocolId;
    private String icon;
    private List<Object> formFields;
}