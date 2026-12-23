package com.newcoze.openapi.service.service.workflow;

import java.util.List;

import com.newcoze.openapi.api.WorkflowRunHistoryAPI;
import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.workflows.run.RetrieveRunHistoryReq;
import com.newcoze.openapi.client.workflows.run.RetrieveRunHistoryResp;
import com.newcoze.openapi.client.workflows.run.model.WorkflowRunHistory;
import com.newcoze.openapi.service.utils.Utils;

public class WorkflowRunHistoryService {
  private final WorkflowRunHistoryAPI workflowRunHistoryAPI;

  public WorkflowRunHistoryService(WorkflowRunHistoryAPI workflowRunAPI) {
    this.workflowRunHistoryAPI = workflowRunAPI;
  }

  /*
   * After the workflow runs async, retrieve the execution results.
   * docs cn: https://www.client.cn/docs/developer_guides/workflow_history
   * docs en: https://www.client.com/docs/developer_guides/workflow_history
   * */
  public RetrieveRunHistoryResp retrieve(RetrieveRunHistoryReq req) {
    BaseResponse<List<WorkflowRunHistory>> resp =
        Utils.execute(workflowRunHistoryAPI.retrieve(req.getWorkflowID(), req.getExecuteID(), req));
    return RetrieveRunHistoryResp.builder()
        .histories(resp.getData())
        .logID(resp.getLogID())
        .build();
  }
}
