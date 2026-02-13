package com.in2it.cats.workstation.model;

import com.in2it.cats.workstation.enums.MessageType;
import lombok.Data;

@Data
public class EventMessage {

    private MessageType type;
    private String message;
    private String room;
    private EventRequestDTO eventRequestDTO;

    public EventMessage() {
    }

    public EventMessage(MessageType type, String message, EventRequestDTO eventRequestDTO) {
        this.type = type;
        this.message = message;
        this.eventRequestDTO = eventRequestDTO;
    }
}
