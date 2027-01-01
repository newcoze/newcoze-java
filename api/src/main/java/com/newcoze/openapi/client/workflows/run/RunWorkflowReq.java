package com.newcoze.openapi.client.workflows.run;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseReq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RunWorkflowReq extends BaseReq {
  @JsonProperty("workflow_id")
  @NonNull
  private String workflowID;

  /**
   * Workflow input parameters. Typed as {@code Object} for compatibility with both {@code
   * Map<String, Object>} and raw JSON {@code String} (e.g. {@code "{\"query\":\"hi\"}"}) accepted
   * by {@code /v1/workflows/run}.
   */
  @JsonProperty("parameters")
  private Object parameters;

  @JsonProperty("is_async")
  private Boolean isAsync;

  @JsonProperty("workflow_version")
  private String workflowVersion;
}
