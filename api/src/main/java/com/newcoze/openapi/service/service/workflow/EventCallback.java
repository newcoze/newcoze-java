package com.newcoze.openapi.service.service.workflow;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

import com.newcoze.openapi.client.exception.NewcozeApiException;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEvent;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEventType;
import com.newcoze.openapi.service.service.common.AbstractEventCallback;

import io.reactivex.FlowableEmitter;

public class EventCallback extends AbstractEventCallback<WorkflowEvent> {
  private final boolean raiseOnError;

  public EventCallback(FlowableEmitter<WorkflowEvent> emitter) {
    this(emitter, true);
  }

  public EventCallback(FlowableEmitter<WorkflowEvent> emitter, boolean raiseOnError) {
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
    if (!eventLine.containsKey("id")) {
      eventLine.put("id", "0");
    }
    if (!eventLine.containsKey("data")) {
      WorkflowEventType evType = WorkflowEventType.fromString(event);
      if (!WorkflowEventType.DONE.equals(evType) && !WorkflowEventType.ERROR.equals(evType)) {
        return false;
      }
      eventLine.put("data", "");
    }

    WorkflowEvent eventData = WorkflowEvent.parseEvent(eventLine, logID);

    if (eventData != null) {
      if (raiseOnError && WorkflowEventType.ERROR.equals(eventData.getEvent())) {
        int code =
            eventData.getError() != null && eventData.getError().getErrorCode() != 0
                ? eventData.getError().getErrorCode()
                : -1;
        String msg =
            eventData.getError() != null
                    && eventData.getError().getErrorMessage() != null
                    && !eventData.getError().getErrorMessage().isEmpty()
                ? eventData.getError().getErrorMessage()
                : "workflow stream failed with Error event";
        String errLogID =
            eventData.getLogID() != null && !eventData.getLogID().isEmpty()
                ? eventData.getLogID()
                : logID;
        throw new NewcozeApiException(code, msg, errLogID);
      }
      emitter.onNext(eventData);
      return eventData.isDone();
    }
    return false;
  }
}
