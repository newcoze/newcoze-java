package com.newcoze.openapi.service.service.workflow;

import com.newcoze.openapi.api.WorkflowChatAPI;
import com.newcoze.openapi.client.common.ChatEvent;
import com.newcoze.openapi.client.workflows.chat.ClearChatContextReq;
import com.newcoze.openapi.client.workflows.chat.ClearChatContextResp;
import com.newcoze.openapi.client.workflows.chat.WorkflowChatReq;
import com.newcoze.openapi.service.service.common.ChatStream;
import com.newcoze.openapi.service.utils.Utils;

import io.reactivex.Flowable;

public class WorkflowChatService {

  private final WorkflowChatAPI workflowChatAPI;

  public WorkflowChatService(WorkflowChatAPI workflowChatAPI) {
    this.workflowChatAPI = workflowChatAPI;
  }

  /** POST /v1/workflows/chat */
  public Flowable<ChatEvent> stream(WorkflowChatReq req) {
    return ChatStream.stream(workflowChatAPI.stream(req, req));
  }

  /** POST /v1/workflows/chat/clear */
  public ClearChatContextResp clear(ClearChatContextReq req) {
    return Utils.execute(workflowChatAPI.clear(req, req)).getData();
  }
}
