package com.in2it.cats.workstation.constants;

public final class Constants {
    private Constants() {
    }
    public static final String MESSAGE="message";
    public static final String DATA_LAKE_GET_ALL_DATA = "query";
    public static final String LOGID = "logid";
    public static final String ERROR_FETCHING_LOGS = "Error fetching logs";
    public static final String TOTAL_COUNT = "count";
    public static final String WORKSTATION_IS_NULL = "Work Station doesn't exist";
    public static final String PROPERTIES = "properties";

    public static final String SEVERITY = "severity";
    public static final String SCHEMA_NAME = "schemaName";
    public static final String SEVERITY_COUNT = "severity_count";
//    public static final String SEVERITY_KEYWORD = "severity.keyword";
    public static final String SEVERITY_KEYWORD = "severity";
    public static final String PERCENTAGE = "percentage";
    public static final String VALUE = "value";

    public static final String WORKSTATION_SAVE_QUERY_INDEX_NAME = "workstation_search_query";
    public static final String QUERY_NAME_NOT_UNIQUE = "Query name is not unique";
    public static final String FAILED_ELASTICSEARCH = "Failed to execute query to Elasticsearch";
    public static final String HEADERS = "headers";
    public static final String HEADERS_VALUES = "header_values";

    public static final String CONNECTION_NAME = "connection_name";
    public static final String DAY = "Day";
    public static final String WEEK = "Week";
    public static final String CURRENT = "current_data";
    public static final String PREVIOUS = "previous_data";


    public static final String Header_IS_NULL = "Header doesn't exist";
    public static final String NUMBER_OF_SHARDS = "number_of_shards";
    public static final String NUMBER_OF_REPLICAS = "number_of_replicas";
    public static final String INDEX_REFRESH_INTERVAL = "index.refresh_interval";
    public static final String INDEX_MAX_RESULT_WINDOW = "index.max_result_window";
    public static final int SHARDS = 3;
    public static final int REPLICAS = 2;
    public static final int MAXSEGMENTS = 1;
    public static final int REFRESH_INTERVAL = 1000; // 1 second
    public static final String INDEX_TRANSLOG_DURABILITY = "index.translog.durability";
    public static final String INDEX_MERGE_POLICY = "index.merge.policy.max_merged_segment";
    public static final String SOCKET_EVENT_INDEX = "events";

    public static final String SIMILAR_EVENTS = "similar_events";
    public static final String RESOLUTION_CATEGORY = "resolution_category";
    public static final String ALERT_SCHEMA_NAME = "alerts";
    public static final String ALERT_STATUS = "alertStatus";
    public static final String SOCKET_ALERT_INDEX = "alerts";
    public static final String ID="id";
    public static final String ALERT_ID = "alertId";

    public static final String TIMESTAMP = "timestamp";
    public static final String TITLE = "title";
    public static final String OPERATIONAL_EFFICIENCY = "Operational Efficiency";
    public static final String CHECKED = "checked";
    public static final String STATS = "stats";
    public static final String TOTAL_ALERT_VOLUME = "Total Alerts Volume";
    public static final String DOWN = "down";
    public static final String UP = "up";
    public static final String ALERT_TO_TICKET_RATIO = "Alerts to Ticket Ratio";
    public static final String TICKET_RESOLUTION = "Ticket Resolution %";
    public static final String CRITICAL_ALERTS_UNACKNOWLEDGED = "Critical Alerts Unacknowledged";
    public static final String ACTIONED_ALERT = "Actioned Alerts %";
    public static final String CRITICAL = "Critical";
    public static final String DECIMAL_FORMAT = "0.00";
    public static final String PERCENTILE = "%";
    public static final String TICKET_ID = "ticketId";
    public static final String EVENT_TO_ALERT_RATIO = "Event to Alert Ratio";
    public static final String ALERT_QUALITY_ACCURACY = "Alert Quality & Accuracy";

    public static final String CURRENT_TOTAL_ALERT = "currentTotalAlertCount";
    public static final String PREVIOUS_TOTAL_ALERT = "previousTotalAlertCount";
    public static final String CURRENT_ALERT_TICKET = "currentAlertTicketCount";
    public static final String PREVIOUS_ALERT_TICKET = "previousAlertTicketCount";
    public static final String CURRENT_RESOLVED_TICKET = "currentResolvedTicketCount";
    public static final String PREVIOUS_RESOLVED_TICKET = "previousResolvedTicketCount";
    public static final String CURRENT_CRITICAL_UNACK = "currentCriticalUnacknowledgedCount";
    public static final String PREVIOUS_CRITICAL_UNACK = "previousCriticalUnacknowledgedCount";
    public static final String EVENT_ID = "EventID";
    
    public static final String INSTANCES = "instances";
    public static final String COUNT = "count";
    public static final String RUNBOOKS = "runbooks";
    public static final String ALERT_NAME = "alertName";
    public static final String NA="N/A";
    public static final String DOMAIN="domain";
    public static final String SUB_DOMAIN="subDomain";
    public static final String RESOLVED="Resolved";
    public static final String ALL="All";
    public static final String EPOCH_MILLIS = "epoch_millis";
    public static final String AGG_NAME = "total_incident_count";
	public static final String ALERT_STATUS_RESOLVED = "Resolved";
	public static final String INCIDENT_COUNT = "incidentCount";

    public static final String TENANT_ADAPTER = "tenant_adapter";
    public static final String MAPPING_OF_INDEX = "mapping_of_index";

    public static final String DOMAIN_ID = "domain.$id";
    public static final String ADAPTER_ID = "_id";
    public static final String ADAPTER_ID_STR = "adapterIdStr";
    public static final String ADAPTER_ID_LOOKUP = "adapter_id";

    public static final String MAPPINGS = "mappings";
    public static final String MAPPING_INDEX_CONNECTION_INFO = "mappings.mapping_index_connection_info";
    public static final String FRIENDLY_NAME = "mappings.mapping_index_connection_info.friendlyName";
    public static final String FRIENDLY_NAMES = "friendlyNames";
    public static final String TO_STRING = "$toString";
    public static final String ADD_FIELDS = "$addFields";
    public static final String TICKET_ID_KEY = "ticketIdKey";
    public static final String SEARCH_AFTER_KEY = "searchAfterKey";

}
