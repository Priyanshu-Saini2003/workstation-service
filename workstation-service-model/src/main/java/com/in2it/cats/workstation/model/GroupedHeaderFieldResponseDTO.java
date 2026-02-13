package com.in2it.cats.workstation.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class GroupedHeaderFieldResponseDTO {
	@JsonProperty("Event Metadata")
    private List<HeaderFieldResponseDTO> eventMetadata;
	@JsonProperty("Device information")
    private List<HeaderFieldResponseDTO> deviceInformation;
	@JsonProperty("Classification")
    private List<HeaderFieldResponseDTO> classification;

    public GroupedHeaderFieldResponseDTO() {
        this.eventMetadata = new ArrayList<>();
        this.deviceInformation = new ArrayList<>();
        this.classification = new ArrayList<>();
    }
}
