package com.newcoze.openapi.client.dataset.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrievedRecord {
  @JsonProperty("content")
  private String content;

  @JsonProperty("score")
  private Double score;

  @JsonProperty("title")
  private String title;

  @JsonProperty("metadata")
  private Map<String, Object> metadata;
}
