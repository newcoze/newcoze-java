package com.newcoze.openapi.client.common;

import java.util.Map;

import com.newcoze.openapi.service.utils.Utils;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
  @JsonProperty("id")
  private String id;

  @JsonProperty("chat_id")
  private String chatID;

  @JsonProperty("conversation_id")
  private String conversationID;

  @JsonProperty("workflow_id")
  private String workflowID;

  @JsonProperty("section_id")
  private String sectionID;

  @JsonProperty("role")
  private String role;

  @JsonProperty("type")
  private String type;

  @JsonProperty("content")
  private String content;

  @JsonProperty("reasoning_content")
  private String reasoningContent;

  @JsonProperty("content_type")
  private String contentType;

  @JsonProperty("meta_data")
  private Map<String, String> metaData;

  @JsonProperty("created_at")
  private Long createdAt;

  @JsonProperty("updated_at")
  private Long updatedAt;

  public static Message fromJson(String json) {
    return Utils.fromJson(json, Message.class);
  }
}
