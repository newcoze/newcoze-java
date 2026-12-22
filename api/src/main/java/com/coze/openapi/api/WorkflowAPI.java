package com.coze.openapi.api;

import com.coze.openapi.client.common.BaseReq;
import com.coze.openapi.client.common.BaseResponse;
import com.coze.openapi.client.workflows.ListWorkflowResp;
import com.coze.openapi.client.workflows.RetrieveWorkflowResp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Tag;

public interface WorkflowAPI {
  @GET("/v1/workflows")
  Call<BaseResponse<ListWorkflowResp>> list(
      @Query("workflow_mode") String workflowMode,
      @Query("publish_status") String publishStatus,
      @Query("page_num") Integer pageNum,
      @Query("page_size") Integer pageSize,
      @Tag BaseReq baseReq);

  @GET("/v1/workflows/{workflow_id}")
  Call<BaseResponse<RetrieveWorkflowResp>> retrieve(
      @Path("workflow_id") String workflowID,
      @Query("include_input_output") Boolean includeInputOutput,
      @Query("is_debug") Boolean isDebug,
      @Tag BaseReq baseReq);
}
