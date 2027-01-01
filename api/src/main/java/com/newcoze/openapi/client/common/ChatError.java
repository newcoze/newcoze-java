package com.newcoze.openapi.client.common;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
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
  @JsonAlias({"error_message", "error_msg", "message"})
  private String msg;

  /** The debug url of the failed execution, optional. */
  @JsonProperty("debug_url")
  private String debugUrl;

  /** Request log ID when present in the error payload. */
  @JsonProperty("logid")
  private String logid;

  public static ChatError fromJson(String json) {
    if (json == null || json.trim().isEmpty()) {
      return null;
    }
    JsonNode root;
    try {
      root = Utils.getMapper().readTree(json);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    if (root == null || !root.isObject()) {
      return null;
    }

    Integer code = Utils.parseIntNode(root.get("code"));
    if (code == null || code == 0) {
      Integer alt = Utils.parseIntNode(root.get("error_code"));
      if (alt != null && (alt != 0 || code == null)) {
        code = alt;
      }
    }

    String msg = Utils.firstNonEmptyText(root, "msg", "error_message", "error_msg", "message");
    String debugUrl = Utils.firstNonEmptyText(root, "debug_url");
    String logid = Utils.firstNonEmptyText(root, "logid");
    if (logid == null) {
      JsonNode detail = root.get("detail");
      if (detail != null && detail.isObject()) {
        logid = Utils.firstNonEmptyText(detail, "logid");
      }
    }

    return ChatError.builder()
        .code(code != null ? code : 0)
        .msg(msg)
        .debugUrl(debugUrl)
        .logid(logid)
        .build();
  }
}
