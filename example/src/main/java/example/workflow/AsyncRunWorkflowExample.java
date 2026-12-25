package example.workflow;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.newcoze.openapi.client.workflows.run.RetrieveRunHistoryReq;
import com.newcoze.openapi.client.workflows.run.RetrieveRunHistoryResp;
import com.newcoze.openapi.client.workflows.run.RunWorkflowReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowResp;
import com.newcoze.openapi.client.workflows.run.model.WorkflowExecuteStatus;
import com.newcoze.openapi.client.workflows.run.model.WorkflowRunHistory;
import com.newcoze.openapi.service.auth.TokenAuth;
import com.newcoze.openapi.service.service.NewcozeAPI;

import example.example_utils.Utils;

public class AsyncRunWorkflowExample {
  public static void main(String[] args) {
    // Get an access_token through personal access token or oauth.
    String token = System.getenv("NEWCOZE_API_TOKEN");
    TokenAuth authCli = new TokenAuth(token);

    // Init the Newcoze client through the space API key.
    NewcozeAPI client =
        new NewcozeAPI.Builder()
            .baseURL(Utils.getBaseURL())
            .auth(authCli)
            .readTimeout(10000)
            .build();
    ;

    String workflowID = System.getenv("WORKFLOW_ID");

    // if your workflow need input params, you can send them by map
    Map<String, Object> data = new HashMap<>();
    data.put("param name", "param values");

    RunWorkflowReq req =
        RunWorkflowReq.builder()
            .workflowID(workflowID)
            .parameters(data)
            // if you want the workflow run asynchronously, you must set isAsync to true.
            .isAsync(true)
            .build();

    /*
    Call the client.workflows().runs().create() method to create a workflow run. The create method
    is a non-streaming chat and will return a WorkflowRunResult class.
    * */
    RunWorkflowResp resp = client.workflows().runs().create(req);
    System.out.println("Start async workflow run:" + resp.getExecuteID());

    String executeID = resp.getExecuteID();
    boolean isFinished = false;

    while (!isFinished) {
      RetrieveRunHistoryResp historyResp =
          client
              .workflows()
              .runs()
              .histories()
              .retrieve(RetrieveRunHistoryReq.of(workflowID, executeID));
      System.out.println(historyResp);
      WorkflowRunHistory history = historyResp.getHistories().get(0);
      if (history.getExecuteStatus().equals(WorkflowExecuteStatus.FAIL)) {
        System.out.println("Workflow run failed, reason:" + history.getErrorMessage());
        isFinished = true;
        break;
      } else if (history.getExecuteStatus().equals(WorkflowExecuteStatus.RUNNING)) {
        System.out.println("Workflow run is running");
        try {
          TimeUnit.SECONDS.sleep(1);
        } catch (Exception e) {
          e.printStackTrace();
        }
      } else {
        System.out.println("Workflow run success" + history.getOutput());
        isFinished = true;
        break;
      }
    }
  }
}
