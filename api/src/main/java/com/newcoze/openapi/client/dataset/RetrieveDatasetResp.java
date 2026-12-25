package com.newcoze.openapi.client.dataset;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseResp;
import com.newcoze.openapi.client.dataset.model.ResolvedDataset;
import com.newcoze.openapi.client.dataset.model.RetrievedChunk;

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
  @JsonProperty("chunks")
  private List<RetrievedChunk> chunks;

  @JsonProperty("resolved")
  private List<ResolvedDataset> resolved;
}
