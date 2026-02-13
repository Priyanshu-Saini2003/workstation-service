package com.in2it.cats.workstation.model;

import com.in2it.cats.workstation.enums.MessageType;

import lombok.Data;

@Data
public class Message {
    private MessageType type;
    private String message;
    private String room;
    private ElasticDTO elasticDTO;

    public Message() {
    }

    public Message(MessageType type, String message, ElasticDTO elasticDTO) {
        this.type = type;
        this.message = message;
        this.elasticDTO=elasticDTO;
    }
}

