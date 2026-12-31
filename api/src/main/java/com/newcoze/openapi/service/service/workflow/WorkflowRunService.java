package com.newcoze.openapi.service.service.workflow;

import com.newcoze.openapi.api.WorkflowRunAPI;
import com.newcoze.openapi.api.WorkflowRunHistoryAPI;
import com.newcoze.openapi.client.workflows.run.ResumeRunReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowResp;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEvent;
import com.newcoze.openapi.service.utils.Utils;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import okhttp3.ResponseBody;
import retrofit2.Call;

public class WorkflowRunService {

  private final WorkflowRunAPI workflowRunAPI;
  private final WorkflowRunHistoryService historyService;

  public WorkflowRunService(WorkflowRunAPI runAPI, WorkflowRunHistoryAPI historyAPI) {
    this.workflowRunAPI = runAPI;
    this.historyService = new WorkflowRunHistoryService(historyAPI);
  }

  /** POST /v1/workflows/run */
  public RunWorkflowResp create(RunWorkflowReq req) {
    return Utils.execute(workflowRunAPI.run(req, req));
  }

  /**
   * POST /v1/workflows/stream_run
   *
   * <p>By default (`raiseOnError=true`), encountering an SSE `Error` event during execution signals
   * `onError` with a `NewcozeApiException` instead of emitting the Error item. Pass
   * `raiseOnError=false` via {@link #stream(RunWorkflowReq, boolean)} to receive Error events as
   * normal items.
   */
  public Flowable<WorkflowEvent> stream(RunWorkflowReq req) {
    return stream(req, true);
  }

  /** POST /v1/workflows/stream_run with explicit control over whether SSE Error events raise. */
  public Flowable<WorkflowEvent> stream(RunWorkflowReq req, boolean raiseOnError) {
    return stream(workflowRunAPI.stream(req, req), raiseOnError);
  }

  /** POST /v1/workflows/resume (non-streaming) */
  public RunWorkflowResp resume(ResumeRunReq req) {
    return Utils.execute(workflowRunAPI.resume(req, req));
  }

  /**
   * POST /v1/workflows/stream_resume (SSE). Defaults to `raiseOnError=true`: SSE `Error` events are
   * delivered via `onError` as `NewcozeApiException`.
   */
  public Flowable<WorkflowEvent> streamResume(ResumeRunReq req) {
    return streamResume(req, true);
  }

  /** POST /v1/workflows/stream_resume with explicit `raiseOnError` behavior. */
  public Flowable<WorkflowEvent> streamResume(ResumeRunReq req, boolean raiseOnError) {
    return stream(workflowRunAPI.streamResume(req, req), raiseOnError);
  }

  public static Flowable<WorkflowEvent> stream(Call<ResponseBody> apiCall) {
    return stream(apiCall, true);
  }

  public static Flowable<WorkflowEvent> stream(Call<ResponseBody> apiCall, boolean raiseOnError) {
    return Flowable.create(
        emitter -> apiCall.enqueue(new EventCallback(emitter, raiseOnError)),
        BackpressureStrategy.BUFFER);
  }

  public WorkflowRunHistoryService histories() {
    return historyService;
  }
}
