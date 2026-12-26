package com.newcoze.openapi.service.service.dataset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.newcoze.openapi.api.DatasetAPI;
import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.dataset.ListDatasetReq;
import com.newcoze.openapi.client.dataset.ListDatasetResp;
import com.newcoze.openapi.client.dataset.ListDatasetVersionsResp;
import com.newcoze.openapi.client.dataset.RetrieveDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetResp;
import com.newcoze.openapi.client.dataset.model.Dataset;
import com.newcoze.openapi.client.dataset.model.DatasetVersion;
import com.newcoze.openapi.client.dataset.model.RetrievalSetting;
import com.newcoze.openapi.client.dataset.model.RetrievedRecord;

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
                Collections.singletonList(
                    Dataset.builder()
                        .datasetID("1000001")
                        .name("FAQ")
                        .latestVersion("v1.0.0")
                        .build()))
            .build();
    when(listCall.execute())
        .thenReturn(
            Response.success(BaseResponse.<ListDatasetResp>builder().data(listResp).build()));
    when(datasetAPI.list(any(), any(), any(), any())).thenReturn(listCall);

    PageResp<Dataset> page = datasetService.list(ListDatasetReq.builder().name("FAQ").build());
    assertEquals(1, page.getTotal());
    assertEquals("v1.0.0", page.getItems().get(0).getLatestVersion());

    Call<RetrieveDatasetResp> retCall = mock(Call.class);
    RetrieveDatasetResp retResp =
        RetrieveDatasetResp.builder()
            .knowledgeID("1000001")
            .version("v1.0.0")
            .releaseID("8001")
            .records(
                Collections.singletonList(
                    RetrievedRecord.builder()
                        .title("guide.md")
                        .content("hi")
                        .score(0.92)
                        .build()))
            .build();
    when(retCall.execute()).thenReturn(Response.success(retResp));
    when(datasetAPI.retrieve(any(), any())).thenReturn(retCall);

    RetrieveDatasetResp got =
        datasetService.retrieve(
            RetrieveDatasetReq.builder()
                .knowledgeID("1000001")
                .version("v1.0.0")
                .query("hello")
                .retrievalSetting(RetrievalSetting.builder().topK(5).scoreThreshold(0.5).build())
                .build());
    assertEquals(1, got.getRecords().size());
    assertEquals("v1.0.0", got.getVersion());
    assertEquals("guide.md", got.getRecords().get(0).getTitle());
  }

  @Test
  @SuppressWarnings("unchecked")
  void testListVersions() throws Exception {
    Call<BaseResponse<ListDatasetVersionsResp>> call = mock(Call.class);
    ListDatasetVersionsResp data =
        ListDatasetVersionsResp.builder()
            .totalCount(1)
            .versions(
                Collections.singletonList(
                    DatasetVersion.builder()
                        .datasetID("1000001")
                        .version("v1.0.0")
                        .manifestHash("abc123")
                        .publishedAt(1766400000000L)
                        .build()))
            .build();
    when(call.execute())
        .thenReturn(
            Response.success(BaseResponse.<ListDatasetVersionsResp>builder().data(data).build()));
    when(datasetAPI.listVersions(eq("1000001"), eq(20), eq(1), any())).thenReturn(call);

    ListDatasetVersionsResp got = datasetService.listVersions("1000001", 1, 20);
    assertEquals("abc123", got.getVersions().get(0).getManifestHash());
    assertEquals(Long.valueOf(1766400000000L), got.getVersions().get(0).getPublishedAt());
  }

  @Test
  void testInvalidDatasetIDRejectedBeforeHTTP() {
    assertThrows(
        IllegalArgumentException.class, () -> datasetService.listVersions("abc/123", 1, 20));
    verify(datasetAPI, never()).listVersions(any(), any(), any(), any());
  }
}
