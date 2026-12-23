package com.newcoze.openapi.client.workflows;

import com.newcoze.openapi.client.common.BaseReq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ListWorkflowReq extends BaseReq {
  private String workflowMode;

  @Builder.Default private Integer pageNum = 1;
  @Builder.Default private Integer pageSize = 20;
}
