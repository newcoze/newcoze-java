package com.coze.openapi.client.workflows.run;

import com.coze.openapi.client.common.BaseResp;
import com.coze.openapi.client.common.ChatUsage;
import com.coze.openapi.client.workflows.run.model.WorkflowEventInterruptData;
import com.fasterxml.jackson.annotation.JsonProperty;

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
  @JsonProperty("code")
  private Integer code;

  @JsonProperty("msg")
  private String msg;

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
