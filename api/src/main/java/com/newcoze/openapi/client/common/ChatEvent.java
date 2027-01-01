package com.newcoze.openapi.client.common;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.newcoze.openapi.client.exception.NewcozeApiException;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ChatEvent extends BaseResp {
  @JsonProperty("event")
  private ChatEventType event;

  @JsonProperty("chat")
  private Chat chat;

  @JsonProperty("message")
  private Message message;

  @JsonProperty("error")
  private ChatError error;

  public static ChatEvent parseEvent(Map<String, String> eventLine, String logID) {
    return parseEvent(eventLine, logID, true);
  }

  public static ChatEvent parseEvent(
      Map<String, String> eventLine, String logID, boolean raiseOnError) {
    ChatEventType eventType = ChatEventType.fromString(eventLine.get("event"));
    String data = eventLine.get("data");
    if (ChatEventType.DONE.equals(eventType)) {
      return ChatEvent.builder().event(eventType).logID(logID).build();
    }
    if (ChatEventType.ERROR.equals(eventType)) {
      // Chat stream error payload: {"code":4000,"msg":"...","debug_url":"..."}
      ChatError error;
      try {
        error = ChatError.fromJson(data);
      } catch (RuntimeException e) {
        error = ChatError.builder().msg(data != null ? data.trim() : "").build();
      }
      if (error == null) {
        error = ChatError.builder().msg(data != null ? data.trim() : "").build();
      }
      if (error.getCode() == 0) {
        error.setCode(-1);
      }
      String errLogID = (logID != null && !logID.isEmpty()) ? logID : error.getLogid();
      if (raiseOnError) {
        int code = error.getCode() != 0 ? error.getCode() : -1;
        String msg =
            (error.getMsg() != null && !error.getMsg().isEmpty())
                ? error.getMsg()
                : "chat stream failed with error event";
        throw new NewcozeApiException(code, msg, errLogID);
      }
      return ChatEvent.builder().event(eventType).error(error).logID(errLogID).build();
    }
    if (ChatEventType.CONVERSATION_MESSAGE_DELTA.equals(eventType)
        || ChatEventType.CONVERSATION_MESSAGE_COMPLETED.equals(eventType)) {
      return ChatEvent.builder()
          .event(eventType)
          .message(Message.fromJson(data))
          .logID(logID)
          .build();
    }
    if (ChatEventType.CONVERSATION_CHAT_CREATED.equals(eventType)
        || ChatEventType.CONVERSATION_CHAT_IN_PROGRESS.equals(eventType)
        || ChatEventType.CONVERSATION_CHAT_COMPLETED.equals(eventType)
        || ChatEventType.CONVERSATION_CHAT_FAILED.equals(eventType)
        || ChatEventType.CONVERSATION_CHAT_REQUIRES_ACTION.equals(eventType)) {
      return ChatEvent.builder().event(eventType).chat(Chat.fromJson(data)).logID(logID).build();
    }
    return ChatEvent.builder().event(eventType).logID(logID).build();
  }

  public boolean isDone() {
    return ChatEventType.DONE.equals(this.event) || ChatEventType.ERROR.equals(this.event);
  }
}
