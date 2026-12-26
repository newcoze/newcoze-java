package com.newcoze.openapi.service.service.workflow;

import java.util.Collections;
import java.util.List;

import com.newcoze.openapi.api.WorkflowAPI;
import com.newcoze.openapi.api.WorkflowChatAPI;
import com.newcoze.openapi.api.WorkflowRunAPI;
import com.newcoze.openapi.api.WorkflowRunHistoryAPI;
import com.newcoze.openapi.client.common.pagination.PageFetcher;
import com.newcoze.openapi.client.common.pagination.PageNumBasedPaginator;
import com.newcoze.openapi.client.common.pagination.PageRequest;
import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.common.pagination.PageResponse;
import com.newcoze.openapi.client.workflows.ListWorkflowReq;
import com.newcoze.openapi.client.workflows.ListWorkflowResp;
import com.newcoze.openapi.client.workflows.RetrieveWorkflowReq;
import com.newcoze.openapi.client.workflows.RetrieveWorkflowResp;
import com.newcoze.openapi.client.workflows.WorkflowInfo;
import com.newcoze.openapi.service.utils.Utils;

public class WorkflowService {
  private final WorkflowAPI workflowAPI;
  private final WorkflowRunService runService;
  private final WorkflowChatService chatService;

  public WorkflowService(
      WorkflowAPI workflowAPI,
      WorkflowRunAPI runAPI,
      WorkflowRunHistoryAPI historyAPI,
      WorkflowChatAPI chatAPI) {
    this.workflowAPI = workflowAPI;
    this.runService = new WorkflowRunService(runAPI, historyAPI);
    this.chatService = new WorkflowChatService(chatAPI);
  }

  public PageResp<WorkflowInfo> list(ListWorkflowReq req) {
    ListWorkflowReq effectiveReq = req != null ? req : ListWorkflowReq.builder().build();
    int pageNum = effectiveReq.getPageNum() != null ? effectiveReq.getPageNum() : 1;
    int pageSize = effectiveReq.getPageSize() != null ? effectiveReq.getPageSize() : 20;

    PageFetcher<WorkflowInfo> pageFetcher =
        request -> {
          ListWorkflowResp resp =
              Utils.execute(
                      workflowAPI.list(
                          effectiveReq.getWorkflowMode(),
                          request.getPageNum(),
                          request.getPageSize(),
                          effectiveReq))
                  .getData();
          List<WorkflowInfo> items =
              resp != null && resp.getItems() != null ? resp.getItems() : Collections.emptyList();
          boolean hasMore = resp != null && Boolean.TRUE.equals(resp.getHasMore());
          Integer total = resp != null ? resp.getTotalCount() : null;
          return PageResponse.<WorkflowInfo>builder()
              .hasMore(hasMore)
              .data(items)
              .pageNum(request.getPageNum())
              .pageSize(request.getPageSize())
              .total(total)
              .logID(resp != null ? resp.getLogID() : null)
              .build();
        };

    PageNumBasedPaginator<WorkflowInfo> paginator =
        new PageNumBasedPaginator<>(pageFetcher, pageSize);
    PageRequest initialRequest = PageRequest.builder().pageNum(pageNum).pageSize(pageSize).build();
    PageResponse<WorkflowInfo> currentPage = pageFetcher.fetch(initialRequest);

    return PageResp.<WorkflowInfo>builder()
        .total(currentPage.getTotal())
        .items(currentPage.getData())
        .iterator(paginator)
        .hasMore(currentPage.isHasMore())
        .logID(currentPage.getLogID())
        .build();
  }

  public RetrieveWorkflowResp retrieve(RetrieveWorkflowReq req) {
    return Utils.execute(
            workflowAPI.retrieve(
                req.getWorkflowID(), req.getIncludeInputOutput(), req.getIsDebug(), req))
        .getData();
  }

  public WorkflowRunService runs() {
    return runService;
  }

  public WorkflowChatService chat() {
    return chatService;
  }
}
