package com.newcoze.openapi.client.exception;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;

@Data
@Builder
@ToString
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class NewcozeApiException extends RuntimeException {
  @JsonProperty("code")
  private int code;

  @JsonProperty("msg")
  private String msg;

  private String logID;

  public NewcozeApiException(int code, String msg, String logID) {
    super(
        "code="
            + code
            + ", message="
            + (msg != null ? msg : "")
            + ", logid="
            + (logID != null ? logID : ""));
    this.code = code;
    this.msg = msg;
    this.logID = logID;
  }
}
