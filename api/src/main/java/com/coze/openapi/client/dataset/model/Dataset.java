package com.coze.openapi.client.dataset.model;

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

  @JsonProperty("format_type")
  private Integer formatType;

  @JsonProperty("status")
  private DatasetStatus status;

  @JsonProperty("doc_count")
  private Integer docCount;

  @JsonProperty("slice_count")
  private Integer sliceCount;

  @JsonProperty("created_at")
  private Long createdAt;

  @JsonProperty("updated_at")
  private Long updatedAt;
}
