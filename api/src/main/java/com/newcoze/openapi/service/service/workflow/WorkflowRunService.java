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

  /** POST /v1/workflows/stream_run */
  public Flowable<WorkflowEvent> stream(RunWorkflowReq req) {
    return stream(workflowRunAPI.stream(req, req));
  }

  /** POST /v1/workflows/resume (non-streaming) */
  public RunWorkflowResp resume(ResumeRunReq req) {
    return Utils.execute(workflowRunAPI.resume(req, req));
  }

  /** POST /v1/workflows/stream_resume (SSE) */
  public Flowable<WorkflowEvent> streamResume(ResumeRunReq req) {
    return stream(workflowRunAPI.streamResume(req, req));
  }

  public static Flowable<WorkflowEvent> stream(Call<ResponseBody> apiCall) {
    return Flowable.create(
        emitter -> apiCall.enqueue(new EventCallback(emitter)), BackpressureStrategy.BUFFER);
  }

  public WorkflowRunHistoryService histories() {
    return historyService;
  }
}
