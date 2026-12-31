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

  /**
   * POST /v1/workflows/chat. Defaults to `raiseOnError=true`: SSE `error` events signal `onError`
   * with `NewcozeApiException`. Use {@link #stream(WorkflowChatReq, boolean)} with `false` to emit
   * error events as items.
   */
  public Flowable<ChatEvent> stream(WorkflowChatReq req) {
    return stream(req, true);
  }

  /** POST /v1/workflows/chat with explicit `raiseOnError` behavior. */
  public Flowable<ChatEvent> stream(WorkflowChatReq req, boolean raiseOnError) {
    return ChatStream.stream(workflowChatAPI.stream(req, req), raiseOnError);
  }

  /** POST /v1/workflows/chat/clear */
  public ClearChatContextResp clear(ClearChatContextReq req) {
    return Utils.execute(workflowChatAPI.clear(req, req)).getData();
  }
}
