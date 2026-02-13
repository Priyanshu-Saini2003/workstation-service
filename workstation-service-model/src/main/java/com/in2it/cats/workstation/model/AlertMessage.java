package com.in2it.cats.workstation.model;

import com.in2it.cats.workstation.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class AlertMessage {
    private MessageType type;
    private String message;
    private String room;
    private AlertRequestDTO alertRequestDTO;

    public AlertMessage() {
    }

    public AlertMessage(MessageType type, String message, AlertRequestDTO alertRequestDTO) {
        this.type = type;
        this.message = message;
        this.alertRequestDTO = alertRequestDTO;
    }
}
