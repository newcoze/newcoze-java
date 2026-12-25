package com.newcoze.openapi.client.dataset.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DatasetVersion {
  @JsonProperty("dataset_id")
  private String datasetID;

  @JsonProperty("version")
  private String version;

  @JsonProperty("release_id")
  private String releaseID;

  @JsonProperty("doc_count")
  private Integer docCount;

  @JsonProperty("slice_count")
  private Integer sliceCount;

  @JsonProperty("manifest_hash")
  private String manifestHash;

  @JsonProperty("published_at")
  private Long publishedAt;
}
