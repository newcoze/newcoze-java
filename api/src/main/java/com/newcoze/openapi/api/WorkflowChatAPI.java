package com.newcoze.openapi.api;

import com.newcoze.openapi.client.common.BaseReq;
import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.workflows.chat.ClearChatContextReq;
import com.newcoze.openapi.client.workflows.chat.ClearChatContextResp;
import com.newcoze.openapi.client.workflows.chat.WorkflowChatReq;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Streaming;
import retrofit2.http.Tag;

public interface WorkflowChatAPI {
  @POST("/v1/workflows/chat")
  @Streaming
  Call<ResponseBody> stream(@Body WorkflowChatReq req, @Tag BaseReq baseReq);

  @POST("/v1/workflows/chat/clear")
  Call<BaseResponse<ClearChatContextResp>> clear(
      @Body ClearChatContextReq req, @Tag BaseReq baseReq);
}
