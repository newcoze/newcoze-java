package com.newcoze.openapi.client.workflows.run.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowEventInterruptData {
  @JsonProperty("event_id")
  private String eventID;

  @JsonProperty("type")
  private Integer type;

  @JsonProperty("data")
  private String data;

  @JsonProperty("required_parameters")
  private Map<String, Object> requiredParameters;
}
