package com.newcoze.openapi.client.workflows.chat;

import com.newcoze.openapi.client.common.BaseReq;
import com.fasterxml.jackson.annotation.JsonProperty;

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
public class ClearChatContextReq extends BaseReq {
  @JsonProperty("conversation_id")
  @NonNull
  private String conversationID;

  @JsonProperty("workflow_id")
  private String workflowID;
}
