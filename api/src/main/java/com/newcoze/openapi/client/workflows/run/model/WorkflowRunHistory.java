package com.newcoze.openapi.client.workflows.run.model;

import com.newcoze.openapi.client.common.ChatUsage;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowRunHistory {
  @JsonProperty("execute_id")
  private String executeID;

  @JsonProperty("workflow_id")
  private String workflowID;

  @JsonProperty("execute_status")
  private WorkflowExecuteStatus executeStatus;

  @JsonProperty("run_mode")
  private WorkflowRunMode runMode;

  @JsonProperty("logid")
  private String logID;

  @JsonProperty("create_time")
  private Long createTime;

  @JsonProperty("update_time")
  private Long updateTime;

  @JsonProperty("input")
  private String input;

  @JsonProperty("output")
  private String output;

  @JsonProperty("usage")
  private ChatUsage usage;

  @JsonProperty("error_code")
  private String errorCode;

  @JsonProperty("error_message")
  private String errorMessage;

  @JsonProperty("debug_url")
  private String debugUrl;
}
