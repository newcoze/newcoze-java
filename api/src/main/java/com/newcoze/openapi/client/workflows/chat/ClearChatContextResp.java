package com.newcoze.openapi.client.workflows.chat;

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
public class ClearChatContextResp extends BaseResp {
  @JsonProperty("id")
  private String id;

  @JsonProperty("conversation_id")
  private String conversationID;

  @JsonProperty("workflow_id")
  private String workflowID;
}
