package com.coze.openapi.api;

import com.coze.openapi.client.common.BaseReq;
import com.coze.openapi.client.common.BaseResponse;
import com.coze.openapi.client.dataset.ListDatasetResp;
import com.coze.openapi.client.dataset.RetrieveDatasetReq;
import com.coze.openapi.client.dataset.RetrieveDatasetResp;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Tag;

public interface DatasetAPI {
  @GET("/v1/datasets")
  Call<BaseResponse<ListDatasetResp>> list(
      @Query("name") String name,
      @Query("format_type") Integer formatType,
      @Query("page_size") Integer pageSize,
      @Query("page_num") Integer pageNum,
      @Tag BaseReq baseReq);

  @POST("/v1/datasets/retrieve")
  Call<BaseResponse<RetrieveDatasetResp>> retrieve(
      @Body RetrieveDatasetReq req, @Tag BaseReq baseReq);
}
