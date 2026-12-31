package com.newcoze.openapi.service.service.workflow;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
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
    if (line == null) {
      return false;
    }
    String id = "0";
    String event;
    if (line.startsWith("id:")) {
      id = line.substring(3).trim();
      String idLine = reader.readLine();
      if (idLine == null || !idLine.startsWith("event:")) {
        return false;
      }
      event = idLine.substring(6).trim();
    } else if (line.startsWith("event:")) {
      event = line.substring(6).trim();
    } else {
      return false;
    }
    String dataLine = reader.readLine();
    if (dataLine == null || !dataLine.startsWith("data:")) {
      return false;
    }
    String data = dataLine.substring(5).trim();

    Map<String, String> eventLine = new HashMap<>();
    eventLine.put("id", id);
    eventLine.put("event", event);
    eventLine.put("data", data);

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
