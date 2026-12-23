package com.newcoze.openapi.client.workflows;

import java.util.Map;

import com.newcoze.openapi.client.common.BaseResp;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RetrieveWorkflowResp extends BaseResp {
  @JsonProperty("workflow_detail")
  private WorkflowInfo workflowDetail;

  @JsonProperty("input")
  private Map<String, Object> input;

  @JsonProperty("output")
  private Map<String, Object> output;

  @JsonProperty("chat_flow_role")
  private Map<String, Object> chatFlowRole;
}
