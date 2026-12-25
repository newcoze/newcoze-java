package com.newcoze.openapi.client.dataset;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseReq;
import com.newcoze.openapi.client.dataset.model.DatasetRef;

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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RetrieveDatasetReq extends BaseReq {
  @JsonProperty("datasets")
  @NonNull
  private List<DatasetRef> datasets;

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
}
