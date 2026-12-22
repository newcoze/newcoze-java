package example.workflow;

import com.coze.openapi.client.common.ChatEvent;
import com.coze.openapi.client.common.ChatEventType;
import com.coze.openapi.client.workflows.chat.ChatInputMessage;
import com.coze.openapi.client.workflows.chat.ClearChatContextReq;
import com.coze.openapi.client.workflows.chat.WorkflowChatReq;
import com.coze.openapi.service.service.CozeAPI;

import example.example_utils.Utils;
import io.reactivex.Flowable;

public class StreamWorkflowChatExample {
  public static void main(String[] args) {
    CozeAPI coze = Utils.getCozeAPIFromEnv();
    String workflowID = System.getenv("NEWCOZE_WORKFLOW_ID");

    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID(workflowID)
            .message(ChatInputMessage.buildText("What can you do?"))
            .build();

    final String[] conversationID = {null};
    Flowable<ChatEvent> resp = coze.workflows().chat().stream(req);
    resp.blockingForEach(
        event -> {
          if (event.getChat() != null && event.getChat().getConversationID() != null) {
            conversationID[0] = event.getChat().getConversationID();
          }
          if (ChatEventType.CONVERSATION_MESSAGE_DELTA.equals(event.getEvent())
              && event.getMessage() != null) {
            System.out.print(event.getMessage().getContent());
          }
        });

    if (conversationID[0] != null) {
      coze.workflows()
          .chat()
          .clear(
              ClearChatContextReq.builder()
                  .conversationID(conversationID[0])
                  .workflowID(workflowID)
                  .build());
    }
    coze.shutdownExecutor();
  }
}
