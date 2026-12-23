package com.newcoze.openapi.client.common;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
public abstract class BaseResp {
  private String logID;

  /** Business code of the response, 0 means success. */
  @JsonProperty("code")
  private Integer code;

  /** Description of the failure, empty on success. */
  @JsonProperty("msg")
  private String msg;
}
