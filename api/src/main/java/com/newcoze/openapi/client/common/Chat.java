package com.newcoze.openapi.client.common;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.service.utils.Utils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chat {
  @JsonProperty("id")
  private String id;

  @JsonProperty("conversation_id")
  private String conversationID;

  @JsonProperty("workflow_id")
  private String workflowID;

  @JsonProperty("section_id")
  private String sectionID;

  @JsonProperty("execute_id")
  private String executeID;

  @JsonProperty("created_at")
  private Long createdAt;

  @JsonProperty("completed_at")
  private Long completedAt;

  @JsonProperty("failed_at")
  private Long failedAt;

  @JsonProperty("meta_data")
  private Map<String, String> metaData;

  @JsonProperty("last_error")
  private ChatError lastError;

  @JsonProperty("status")
  private ChatStatus status;

  @JsonProperty("usage")
  private ChatUsage usage;

  public static Chat fromJson(String json) {
    return Utils.fromJson(json, Chat.class);
  }
}
