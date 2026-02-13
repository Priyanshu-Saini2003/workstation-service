package com.in2it.cats.workstation.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "alert_custom_view")
public class AlertCustomViewEntity {
	 @Id
    private String id;
	private String name;
	private long startTime;
	private long endTime;
	private AlertFilterData alertFilterData;
	
	@Data
	public static class AlertFilterData{
	           
			   List<AlertMetaData> alertMetaData;
			   TimestampRange timestamp;

	}
	@Data
	public static class TimestampRange {
	    private long from;
	    private long to;

	}
	@Data
	public static class AlertMetaData {
	    private String headerName;
	    private String count;
	    private List<ValuesList> valuesList;

	}

	@Data
	public static class ValuesList {
	    private String name;
	    private boolean checked;

	}
}
