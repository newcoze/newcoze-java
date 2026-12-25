package example.workflow;

import java.util.HashMap;
import java.util.Map;

import com.newcoze.openapi.client.workflows.run.RunWorkflowReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowResp;
import com.newcoze.openapi.service.auth.TokenAuth;
import com.newcoze.openapi.service.service.NewcozeAPI;

import example.example_utils.Utils;

/*
This example describes how to use the workflow interface to chat.
* */
public class RunWorkflowExample {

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
    RunWorkflowReq req = RunWorkflowReq.builder().workflowID(workflowID).parameters(data).build();

    RunWorkflowResp resp = client.workflows().runs().create(req);
    System.out.println(resp);
  }
}
