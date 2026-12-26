package com.newcoze.openapi.client.dataset;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseReq;
import com.newcoze.openapi.client.dataset.model.RetrievalSetting;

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
  @JsonProperty("knowledge_id")
  @NonNull
  private String knowledgeID;

  @JsonProperty("version")
  private String version;

  @JsonProperty("query")
  @NonNull
  private String query;

  @JsonProperty("retrieval_setting")
  private RetrievalSetting retrievalSetting;

  @JsonProperty("search_type")
  private String searchType;

  @JsonProperty("enable_rerank")
  private Boolean enableRerank;
}
