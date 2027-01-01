package com.newcoze.openapi.service.service.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

import com.newcoze.openapi.client.common.ChatEvent;
import com.newcoze.openapi.client.common.ChatEventType;

import io.reactivex.FlowableEmitter;

public class ChatEventCallback extends AbstractEventCallback<ChatEvent> {
  private final boolean raiseOnError;

  public ChatEventCallback(FlowableEmitter<ChatEvent> emitter) {
    this(emitter, true);
  }

  public ChatEventCallback(FlowableEmitter<ChatEvent> emitter, boolean raiseOnError) {
    super(emitter);
    this.raiseOnError = raiseOnError;
  }

  @Override
  protected boolean processLine(String line, BufferedReader reader, String logID)
      throws IOException {
    if (line == null || line.isEmpty()) {
      return false;
    }
    Map<String, String> eventLine = readEventBlock(line, reader);
    String event = eventLine.get("event");
    if (event == null || event.isEmpty()) {
      return false;
    }
    if (!eventLine.containsKey("data")) {
      ChatEventType evType = ChatEventType.fromString(event);
      if (!ChatEventType.DONE.equals(evType) && !ChatEventType.ERROR.equals(evType)) {
        return false;
      }
      eventLine.put("data", "");
    }

    ChatEvent eventData = ChatEvent.parseEvent(eventLine, logID, raiseOnError);
    if (eventData == null) {
      return false;
    }

    emitter.onNext(eventData);
    return ChatEventType.DONE.equals(eventData.getEvent());
  }
}
