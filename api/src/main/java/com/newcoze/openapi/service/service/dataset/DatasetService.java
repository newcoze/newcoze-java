package com.newcoze.openapi.service.service.dataset;

import java.util.Collections;
import java.util.List;

import com.newcoze.openapi.api.DatasetAPI;
import com.newcoze.openapi.client.common.BaseReq;
import com.newcoze.openapi.client.common.pagination.PageFetcher;
import com.newcoze.openapi.client.common.pagination.PageNumBasedPaginator;
import com.newcoze.openapi.client.common.pagination.PageRequest;
import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.common.pagination.PageResponse;
import com.newcoze.openapi.client.dataset.ListDatasetReq;
import com.newcoze.openapi.client.dataset.ListDatasetResp;
import com.newcoze.openapi.client.dataset.ListDatasetVersionsResp;
import com.newcoze.openapi.client.dataset.RetrieveDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetResp;
import com.newcoze.openapi.client.dataset.model.Dataset;
import com.newcoze.openapi.service.utils.Utils;

public class DatasetService {
  private final DatasetAPI api;

  public DatasetService(DatasetAPI api) {
    this.api = api;
  }

  /** GET /v1/datasets */
  public PageResp<Dataset> list(ListDatasetReq req) {
    ListDatasetReq effectiveReq = req != null ? req : ListDatasetReq.builder().build();
    int pageNum = effectiveReq.getPageNum() != null ? effectiveReq.getPageNum() : 1;
    int pageSize = effectiveReq.getPageSize() != null ? effectiveReq.getPageSize() : 20;

    PageFetcher<Dataset> pageFetcher =
        request -> {
          ListDatasetResp resp =
              Utils.execute(
                      api.list(
                          effectiveReq.getName(),
                          request.getPageSize(),
                          request.getPageNum(),
                          effectiveReq))
                  .getData();
          List<Dataset> list =
              resp != null && resp.getDatasetList() != null
                  ? resp.getDatasetList()
                  : Collections.emptyList();
          int total = resp != null && resp.getTotalCount() != null ? resp.getTotalCount() : 0;
          boolean hasMore =
              resp != null && resp.getHasMore() != null
                  ? Boolean.TRUE.equals(resp.getHasMore())
                  : (long) request.getPageNum() * request.getPageSize() < total;
          return PageResponse.<Dataset>builder()
              .hasMore(hasMore)
              .data(list)
              .pageNum(request.getPageNum())
              .logID(resp != null ? resp.getLogID() : null)
              .pageSize(request.getPageSize())
              .total(total)
              .build();
        };

    PageNumBasedPaginator<Dataset> paginator = new PageNumBasedPaginator<>(pageFetcher, pageSize);
    PageRequest initialRequest = PageRequest.builder().pageNum(pageNum).pageSize(pageSize).build();
    PageResponse<Dataset> currentPage = pageFetcher.fetch(initialRequest);

    return PageResp.<Dataset>builder()
        .total(currentPage.getTotal())
        .items(currentPage.getData())
        .iterator(paginator)
        .hasMore(currentPage.isHasMore())
        .logID(currentPage.getLogID())
        .build();
  }

  /** POST /v1/datasets/retrieval (Dify External Knowledge API + Version) */
  public RetrieveDatasetResp retrieve(RetrieveDatasetReq req) {
    if (req == null || req.getKnowledgeID() == null || req.getKnowledgeID().trim().isEmpty()) {
      throw new IllegalArgumentException("knowledgeID is required");
    }
    if (req.getQuery() == null || req.getQuery().trim().isEmpty()) {
      throw new IllegalArgumentException("query is required");
    }
    if ("draft".equals(req.getVersion() != null ? req.getVersion().trim() : null)) {
      throw new IllegalArgumentException("version 'draft' is not allowed in OpenAPI retrieval");
    }
    return Utils.execute(api.retrieve(req, req));
  }

  /** GET /v1/datasets/{dataset_id}/versions */
  public ListDatasetVersionsResp listVersions(String datasetID, Integer pageNum, Integer pageSize) {
    if (datasetID == null || !datasetID.matches("\\d+")) {
      throw new IllegalArgumentException("datasetID must be a numeric string");
    }
    int p = pageNum != null && pageNum > 0 ? pageNum : 1;
    int ps = pageSize != null && pageSize > 0 ? pageSize : 20;
    return Utils.execute(api.listVersions(datasetID, ps, p, BaseReq.builder().build())).getData();
  }
}
