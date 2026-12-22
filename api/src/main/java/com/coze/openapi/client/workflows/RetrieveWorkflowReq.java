package com.coze.openapi.client.workflows;

import com.coze.openapi.client.common.BaseReq;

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
public class RetrieveWorkflowReq extends BaseReq {
  @NonNull private String workflowID;
  private Boolean includeInputOutput;
  private Boolean isDebug;
}
