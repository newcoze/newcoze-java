package com.newcoze.openapi.client.workflows;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseResp;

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
public class ListWorkflowResp extends BaseResp {
  @JsonProperty("items")
  private List<WorkflowInfo> items;

  @JsonProperty("has_more")
  private Boolean hasMore;

  @JsonProperty("total_count")
  private Integer totalCount;
}
