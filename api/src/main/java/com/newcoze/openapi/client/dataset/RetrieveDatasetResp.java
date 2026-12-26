package com.newcoze.openapi.client.dataset;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseResp;
import com.newcoze.openapi.client.dataset.model.RetrievedRecord;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RetrieveDatasetResp extends BaseResp {
  @JsonProperty("records")
  private List<RetrievedRecord> records;

  @JsonProperty("knowledge_id")
  private String knowledgeID;

  @JsonProperty("version")
  private String version;

  @JsonProperty("release_id")
  private String releaseID;

  @JsonProperty("manifest_hash")
  private String manifestHash;
}
