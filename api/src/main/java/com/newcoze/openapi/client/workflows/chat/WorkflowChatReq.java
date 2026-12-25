package com.newcoze.openapi.client.workflows.chat;

import java.util.Map;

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
public class WorkflowChatReq extends BaseReq {
  @JsonProperty("workflow_id")
  @NonNull
  private String workflowID;

  @JsonProperty("message")
  @NonNull
  private ChatInputMessage message;

  @JsonProperty("conversation_id")
  private String conversationID;

  @JsonProperty("parameters")
  private Map<String, Object> parameters;

  @JsonProperty("workflow_version")
  private String workflowVersion;

  @JsonProperty("execute_mode")
  private String executeMode;

  @JsonProperty("suggest_reply_info")
  private Map<String, Object> suggestReplyInfo;
}
