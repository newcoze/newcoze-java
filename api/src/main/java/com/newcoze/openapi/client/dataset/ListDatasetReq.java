package com.newcoze.openapi.client.dataset;

import com.newcoze.openapi.client.common.BaseReq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ListDatasetReq extends BaseReq {
  private String name;
  private Integer formatType;

  @Builder.Default private Integer pageNum = 1;
  @Builder.Default private Integer pageSize = 20;
}
