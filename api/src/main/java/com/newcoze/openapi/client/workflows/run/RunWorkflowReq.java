package com.newcoze.openapi.client.workflows.run;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

  /**
   * Compatibility helper returning {@link #parameters} as a {@code Map<String, Object>} when a map
   * was supplied, or {@code null} otherwise (e.g. when a raw JSON {@code String} was supplied).
   */
  @JsonIgnore
  @SuppressWarnings("unchecked")
  public Map<String, Object> getParametersAsMap() {
    return parameters instanceof Map ? (Map<String, Object>) parameters : null;
  }
}
