package com.in2it.cats.workstation.entity;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection ="buckets" )
public class Buckets {

	@Id
	private String id;

	@Field("groks")
	private List<Grok> groks;

	@Field("bucket_details")
	private List<Bucket> bucketDetails;


	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Bucket{

		@Field("bucket_id")
		@JsonIgnore
		private String bucketId=generateRandomId();

		@Field("bucket_name")
		@JsonProperty("bucket_name")
		private String bucketName;

		@Field("parsed_header")
		@JsonProperty("parsed_header")
		private List<Header> parsedHeaders;

		@Field("parsed_logs")
		@JsonProperty("parsed_logs")
		private List<Map<String, Object>> parsedLogs;

		@Field("unparsed_header")
		@JsonProperty("unparsed_header")
		private List<Header> unParsedHeaders;

		@Field("unparsed_logs")
		@JsonProperty("uparsed_logs")
		private List<String> unparsedLogs;

		@Field("raw_logs")
		@JsonProperty("raw_logs")
		private List<String> rawLogs;

		@Field("raw_header")
		@JsonProperty("raw_header")
		private List<Header> rawHeaders;


		private String generateRandomId() {
			return UUID.randomUUID().toString();
		}
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Grok{

		@Field("grok_id")
		private String grokId;
		@Field("grok_pattern")
		private String grokPattern;
		@Field("bucket_id")
		private String bucketId;

	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Header{

		private String fieldName;

		private String headerName;

		@JsonProperty("active")
		private boolean isActive;

		private String dataType;
	}
}
