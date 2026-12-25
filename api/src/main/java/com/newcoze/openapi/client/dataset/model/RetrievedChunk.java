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
public class RetrievedChunk {
  @JsonProperty("slice_id")
  private String sliceID;

  @JsonProperty("document_id")
  private String documentID;

  @JsonProperty("document_name")
  private String documentName;

  @JsonProperty("dataset_id")
  private String datasetID;

  @JsonProperty("content")
  private String content;

  @JsonProperty("context_content")
  private String contextContent;

  @JsonProperty("score")
  private Double score;

  @JsonProperty("version")
  private String version;

  @JsonProperty("release_id")
  private String releaseID;

  @JsonProperty("manifest_hash")
  private String manifestHash;

  @JsonProperty("extra")
  private Map<String, String> extra;
}
