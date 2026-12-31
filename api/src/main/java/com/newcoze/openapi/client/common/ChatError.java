package com.newcoze.openapi.client.common;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.service.utils.Utils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatError {
  /** The error code. An integer type. 0 indicates success, other values indicate failure. */
  @JsonProperty("code")
  @JsonAlias({"error_code"})
  private int code;

  /** The error message. A string type. */
  @JsonProperty("msg")
  @JsonAlias({"error_message"})
  private String msg;

  /** The debug url of the failed execution, optional. */
  @JsonProperty("debug_url")
  private String debugUrl;

  /** Request log ID when present in the error payload. */
  @JsonProperty("logid")
  private String logid;

  public static ChatError fromJson(String json) {
    return Utils.fromJson(json, ChatError.class);
  }
}
