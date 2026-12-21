package example.service;

import com.coze.openapi.client.common.pagination.PageResp;
import com.coze.openapi.client.workspace.ListWorkspaceReq;
import com.coze.openapi.client.workspace.model.Workspace;
import com.coze.openapi.service.auth.TokenAuth;
import com.coze.openapi.service.service.CozeAPI;

public class SetRequestTimeoutExample {
  public static void main(String[] args) {
    String token = System.getenv("COZE_API_TOKEN");
    TokenAuth authCli = new TokenAuth(token);

    CozeAPI coze =
        new CozeAPI.Builder()
            .baseURL(System.getenv("COZE_API_BASE"))
            .auth(authCli)
            // the developer able to set global request timeout when initializing the client
            .readTimeout(1000)
            .connectTimeout(2000)
            .build();

    /*
     * list workspaces
     * */
    ListWorkspaceReq req =
        ListWorkspaceReq.builder()
            .pageNum(1)
            .pageSize(10)
            // when the developer wants to send a request, they are able to set request timeout for
            // any request
            .connectTimeout(1000)
            .readTimeout(3000)
            .build();
    PageResp<Workspace> workspaces = coze.workspaces().list(req);
    System.out.println(workspaces.getItems());
    System.out.println(workspaces.getLogID());
  }
}
