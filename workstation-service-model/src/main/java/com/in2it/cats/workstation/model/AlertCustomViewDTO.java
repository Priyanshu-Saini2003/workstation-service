package com.in2it.cats.workstation.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertCustomViewDTO {
	    private String id;
	    private String name;
	    private long startTime;
	    private long endTime;
	    private AlertFilterDataDto alertFilterData;

	    @Data
	    @NoArgsConstructor
	    @AllArgsConstructor
	    public static class AlertFilterDataDto {
	        private List<AlertMetaDataDto> alertMetaData;
	        private TimestampRangeDto timestamp;
	    }

	    @Data
	    @NoArgsConstructor
	    @AllArgsConstructor
	    public static class TimestampRangeDto {
	        private long from;
	        private long to;
	    }

	    @Data
	    @NoArgsConstructor
	    @AllArgsConstructor
	    public static class AlertMetaDataDto {
	        private String headerName;
	        private String count;
	        private List<ValuesListDto> valuesList;
	    }

	    @Data
	    @NoArgsConstructor
	    @AllArgsConstructor
	    public static class ValuesListDto {
	        private String name;
	        private boolean checked;
	    }
}
