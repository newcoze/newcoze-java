package com.newcoze.openapi.client.workflows.run;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseResp;
import com.newcoze.openapi.client.common.ChatUsage;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEventInterruptData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RunWorkflowResp extends BaseResp {

  @JsonProperty("data")
  private String data;

  @JsonProperty("execute_id")
  private String executeID;

  @JsonProperty("debug_url")
  private String debugUrl;

  @JsonProperty("usage")
  private ChatUsage usage;

  @JsonProperty("interrupt_data")
  private WorkflowEventInterruptData interruptData;
}
