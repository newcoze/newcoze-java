package com.coze.openapi.client.dataset;

import java.util.List;

import com.coze.openapi.client.common.BaseReq;
import com.fasterxml.jackson.annotation.JsonProperty;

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
public class RetrieveDatasetReq extends BaseReq {
  @JsonProperty("dataset_ids")
  @NonNull
  private List<String> datasetIDs;

  @JsonProperty("query")
  @NonNull
  private String query;

  @JsonProperty("search_type")
  private String searchType;

  @JsonProperty("top_k")
  private Integer topK;

  @JsonProperty("min_score")
  private Double minScore;

  @JsonProperty("enable_rerank")
  private Boolean enableRerank;

  @JsonProperty("document_ids")
  private List<String> documentIDs;
}
