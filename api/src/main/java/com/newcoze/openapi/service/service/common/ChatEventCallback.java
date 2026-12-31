package com.newcoze.openapi.service.service.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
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
    if (line.startsWith("event:")) {
      String event = line.substring(6).trim();
      String dataLine = reader.readLine();
      if (dataLine == null || !dataLine.startsWith("data:")) {
        return false;
      }
      String data = dataLine.substring(5).trim();

      Map<String, String> eventLine = new HashMap<>();
      eventLine.put("event", event);
      eventLine.put("data", data);

      ChatEvent eventData = ChatEvent.parseEvent(eventLine, logID, raiseOnError);
      if (eventData == null) {
        return false;
      }

      emitter.onNext(eventData);
      return ChatEventType.DONE.equals(eventData.getEvent());
    }
    return false;
  }
}
