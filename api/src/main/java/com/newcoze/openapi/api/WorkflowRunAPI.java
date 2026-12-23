package com.newcoze.openapi.api;

import com.newcoze.openapi.client.common.BaseReq;
import com.newcoze.openapi.client.workflows.run.ResumeRunReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowResp;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Streaming;
import retrofit2.http.Tag;

public interface WorkflowRunAPI {

  @POST("/v1/workflows/run")
  Call<RunWorkflowResp> run(@Body RunWorkflowReq req, @Tag BaseReq baseReq);

  @POST("/v1/workflows/stream_run")
  @Streaming
  Call<ResponseBody> stream(@Body RunWorkflowReq req, @Tag BaseReq baseReq);

  @POST("/v1/workflows/resume")
  Call<RunWorkflowResp> resume(@Body ResumeRunReq req, @Tag BaseReq baseReq);

  @POST("/v1/workflows/stream_resume")
  @Streaming
  Call<ResponseBody> streamResume(@Body ResumeRunReq req, @Tag BaseReq baseReq);
}
