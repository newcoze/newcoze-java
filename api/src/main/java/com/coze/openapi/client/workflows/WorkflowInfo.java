package com.coze.openapi.client.workflows;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowInfo {
  @JsonProperty("workflow_id")
  private String workflowID;

  @JsonProperty("workflow_name")
  private String workflowName;

  @JsonProperty("workflow_mode")
  private String workflowMode;

  @JsonProperty("description")
  private String description;

  @JsonProperty("icon_url")
  private String iconURL;

  @JsonProperty("latest_version")
  private String latestVersion;

  @JsonProperty("created_at")
  private Long createdAt;

  @JsonProperty("updated_at")
  private Long updatedAt;
}
