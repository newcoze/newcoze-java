package com.newcoze.openapi.client.dataset.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dataset {
  @JsonProperty("dataset_id")
  private String datasetID;

  @JsonProperty("name")
  private String name;

  @JsonProperty("description")
  private String description;

  @JsonProperty("icon_uri")
  private String iconUri;

  @JsonProperty("source_type")
  private Integer sourceType;

  @JsonProperty("latest_version")
  private String latestVersion;

  @JsonProperty("latest_release_id")
  private String latestReleaseID;

  @JsonProperty("doc_count")
  private Integer docCount;

  @JsonProperty("slice_count")
  private Integer sliceCount;
}
