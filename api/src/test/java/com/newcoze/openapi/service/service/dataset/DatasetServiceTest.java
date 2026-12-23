package com.newcoze.openapi.service.service.dataset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.newcoze.openapi.api.DatasetAPI;
import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.dataset.ListDatasetReq;
import com.newcoze.openapi.client.dataset.ListDatasetResp;
import com.newcoze.openapi.client.dataset.RetrieveDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetResp;
import com.newcoze.openapi.client.dataset.model.Dataset;
import com.newcoze.openapi.client.dataset.model.RetrievedChunk;

import retrofit2.Call;
import retrofit2.Response;

class DatasetServiceTest {
  private DatasetAPI datasetAPI;
  private DatasetService datasetService;

  @BeforeEach
  void setUp() {
    datasetAPI = mock(DatasetAPI.class);
    datasetService = new DatasetService(datasetAPI);
  }

  @Test
  @SuppressWarnings("unchecked")
  void testListAndRetrieve() throws Exception {
    Call<BaseResponse<ListDatasetResp>> listCall = mock(Call.class);
    ListDatasetResp listResp =
        ListDatasetResp.builder()
            .totalCount(1)
            .datasetList(
                Collections.singletonList(Dataset.builder().datasetID("ds-1").name("FAQ").build()))
            .build();
    when(listCall.execute())
        .thenReturn(
            Response.success(BaseResponse.<ListDatasetResp>builder().data(listResp).build()));
    when(datasetAPI.list(any(), any(), any(), any(), any())).thenReturn(listCall);

    PageResp<Dataset> page = datasetService.list(ListDatasetReq.builder().name("FAQ").build());
    assertEquals(1, page.getTotal());
    assertEquals("ds-1", page.getItems().get(0).getDatasetID());

    Call<BaseResponse<RetrieveDatasetResp>> retCall = mock(Call.class);
    RetrieveDatasetResp retResp =
        RetrieveDatasetResp.builder()
            .chunks(
                Collections.singletonList(
                    RetrievedChunk.builder().sliceID("s-1").content("hi").build()))
            .build();
    when(retCall.execute())
        .thenReturn(
            Response.success(BaseResponse.<RetrieveDatasetResp>builder().data(retResp).build()));
    when(datasetAPI.retrieve(any(), any())).thenReturn(retCall);

    RetrieveDatasetResp got =
        datasetService.retrieve(
            RetrieveDatasetReq.builder()
                .datasetIDs(Collections.singletonList("ds-1"))
                .query("hello")
                .build());
    assertEquals(1, got.getChunks().size());
    assertEquals("s-1", got.getChunks().get(0).getSliceID());
  }
}
