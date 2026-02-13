package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "alert_definition")
public class AlertDefinitionEntity {
    @Id
    private String id;
    private String alertName;
    private String alertDescription;
    private String source;
    private String schemaName;
    private String status;
    private String alertType;
    private List<String> eventClassificationIds;
    private AlertConfiguration alertConfiguration;
    private RuleLogic ruleLogic;
    private List<AlertAction> alertActions;
    private AlertClearLogic alertClearLogic;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AlertClearLogic{
        private boolean isAutoClear;
        private String builderMode;
        private String query;
    }

    @Data
    public static class AlertAction{
        private String alertAction;
        private String tool;
        private String workflowType;
        private String integration;
        private String integrationDataId;
        private Long order;
        private Long waitTime;
        private String timeUnit;
        private String runbookId;
        private String runbookName;
        private boolean isRunbook;
    }


    @Data
    public static class RuleLogic{
        private String ruleQuery;
        private Long runConditionTime;
        private String runConditionTimeUnit;
        private Long searchTime;
        private String searchTimeUnit;
    }

    @Data
    public static class AlertConfiguration{
        private String severity;
        private String groupBy;
        private List<String> category;
        private List<String> associatedSubCategory;
        private List<String> lowLevelCategory;
        private List<String> eventType;
        private List<String> mitreAttack;
        private boolean alertStatus;
        private Long alertWaitTime;
        private String timeUnit;

    }
}
