package com.in2it.cats.workstation.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AlertDetailsResponseDTO {


    private AlertInformation alertInformation;

    private Assigned assigned;

    private TriggerCondition triggerConditions;

    private AlertClearanceCondition alertClearanceConditions;

    private String ticketId;
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class AlertInformation{
        private String automationSuccess;

        private String alertAction;

        private String dueDate;

        private String eventClassificationName;

        private String owner;

        private String assigneeGroup;

        private String eventsCount;

        private String createdDate;
        
        private String timeAgo;
        
        private String resolutionCategory;
        
        private String reason;
        
        private List<String> tags;

    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class Assigned{
        private String status;
        private String name;
        private String picture;

    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class TriggerCondition{
        private String eventClassification;
        private String schema;
        private String dataWarehouse;
        private String alertWaitTime;
        private String conditions;
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class AlertClearanceCondition{

        private String automationSuccess;

        private String conditions;
    }

}
