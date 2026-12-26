package com.newcoze.openapi.client.dataset;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.common.BaseResp;
import com.newcoze.openapi.client.dataset.model.DatasetVersion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ListDatasetVersionsResp extends BaseResp {
  @JsonProperty("versions")
  private List<DatasetVersion> versions;

  @JsonProperty("total_count")
  private Integer totalCount;

  @JsonProperty("has_more")
  private Boolean hasMore;
}
