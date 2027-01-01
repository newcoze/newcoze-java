package com.newcoze.openapi.client.workflows.run.model;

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
public class WorkflowEventError {
  /**
   * Status code. 0 represents a successful API call. Other values indicate that the call has
   * failed. You can determine the detailed reason for the error through the error_message field.
   */
  @JsonProperty("error_code")
  private int errorCode;

  /** Status message. You can get detailed error information when the API call fails. */
  @JsonProperty("error_message")
  private String errorMessage;

  @JsonProperty("debug_url")
  private String debugUrl;

  @JsonProperty("logid")
  private String logid;

  private static Integer parseIntNode(JsonNode node) {
    if (node == null || node.isNull()) {
      return null;
    }
    if (node.isNumber()) {
      return node.intValue();
    }
    if (node.isTextual()) {
      String text = node.asText().trim();
      if (!text.isEmpty()) {
        try {
          return Integer.parseInt(text);
        } catch (NumberFormatException ignored) {
          return null;
        }
      }
    }
    return null;
  }

  private static String firstNonEmptyText(JsonNode root, String... fields) {
    for (String field : fields) {
      JsonNode node = root.get(field);
      if (node != null && node.isTextual()) {
        String text = node.asText();
        if (!text.isEmpty()) {
          return text;
        }
      }
    }
    return null;
  }

  public static WorkflowEventError fromJson(String data) {
    if (data == null || data.trim().isEmpty()) {
      return null;
    }
    JsonNode root;
    try {
      root = Utils.getMapper().readTree(data);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    if (root == null || !root.isObject()) {
      return null;
    }

    Integer code = parseIntNode(root.get("error_code"));
    if (code == null || code == 0) {
      Integer alt = parseIntNode(root.get("code"));
      if (alt != null && (alt != 0 || code == null)) {
        code = alt;
      }
    }

    String message = firstNonEmptyText(root, "error_message", "msg", "message");
    String debugUrl = firstNonEmptyText(root, "debug_url");
    String logid = firstNonEmptyText(root, "logid");
    if (logid == null) {
      JsonNode detail = root.get("detail");
      if (detail != null && detail.isObject()) {
        logid = firstNonEmptyText(detail, "logid");
      }
    }

    return WorkflowEventError.builder()
        .errorCode(code != null ? code : 0)
        .errorMessage(message)
        .debugUrl(debugUrl)
        .logid(logid)
        .build();
  }
}
