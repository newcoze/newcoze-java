package com.coze.openapi.service.service.workflow;

import java.util.Collections;
import java.util.List;

import com.coze.openapi.api.WorkflowAPI;
import com.coze.openapi.api.WorkflowChatAPI;
import com.coze.openapi.api.WorkflowRunAPI;
import com.coze.openapi.api.WorkflowRunHistoryAPI;
import com.coze.openapi.client.common.pagination.PageFetcher;
import com.coze.openapi.client.common.pagination.PageNumBasedPaginator;
import com.coze.openapi.client.common.pagination.PageRequest;
import com.coze.openapi.client.common.pagination.PageResp;
import com.coze.openapi.client.common.pagination.PageResponse;
import com.coze.openapi.client.workflows.ListWorkflowReq;
import com.coze.openapi.client.workflows.ListWorkflowResp;
import com.coze.openapi.client.workflows.RetrieveWorkflowReq;
import com.coze.openapi.client.workflows.RetrieveWorkflowResp;
import com.coze.openapi.client.workflows.WorkflowInfo;
import com.coze.openapi.service.utils.Utils;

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
                          effectiveReq.getPublishStatus(),
                          request.getPageNum(),
                          request.getPageSize(),
                          effectiveReq))
                  .getData();
          List<WorkflowInfo> items =
              resp != null && resp.getItems() != null ? resp.getItems() : Collections.emptyList();
          boolean hasMore = resp != null && Boolean.TRUE.equals(resp.getHasMore());
          return PageResponse.<WorkflowInfo>builder()
              .hasMore(hasMore)
              .data(items)
              .pageNum(request.getPageNum())
              .pageSize(request.getPageSize())
              .logID(resp != null ? resp.getLogID() : null)
              .build();
        };

    PageNumBasedPaginator<WorkflowInfo> paginator =
        new PageNumBasedPaginator<>(pageFetcher, pageSize);
    PageRequest initialRequest =
        PageRequest.builder().pageNum(pageNum).pageSize(pageSize).build();
    PageResponse<WorkflowInfo> currentPage = pageFetcher.fetch(initialRequest);

    return PageResp.<WorkflowInfo>builder()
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
