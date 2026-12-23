package com.newcoze.openapi.client.workflows.chat;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatInputMessage {
  @JsonProperty("content")
  @NonNull
  private String content;

  @JsonProperty("content_type")
  @Builder.Default
  private String contentType = "text";

  @JsonProperty("meta_data")
  private Map<String, String> metaData;

  public static ChatInputMessage buildText(String content) {
    return ChatInputMessage.builder().content(content).contentType("text").build();
  }
}
