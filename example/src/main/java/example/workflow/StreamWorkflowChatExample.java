package example.workflow;

import com.newcoze.openapi.client.common.ChatEvent;
import com.newcoze.openapi.client.common.ChatEventType;
import com.newcoze.openapi.client.workflows.chat.ChatInputMessage;
import com.newcoze.openapi.client.workflows.chat.ClearChatContextReq;
import com.newcoze.openapi.client.workflows.chat.WorkflowChatReq;
import com.newcoze.openapi.service.service.NewcozeAPI;

import example.example_utils.Utils;
import io.reactivex.Flowable;

public class StreamWorkflowChatExample {
  public static void main(String[] args) {
    NewcozeAPI client = Utils.getNewcozeAPIFromEnv();
    String workflowID = System.getenv("NEWCOZE_WORKFLOW_ID");

    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID(workflowID)
            .message(ChatInputMessage.buildText("What can you do?"))
            .build();

    final String[] conversationID = {null};
    Flowable<ChatEvent> resp = client.workflows().chat().stream(req);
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
      client
          .workflows()
          .chat()
          .clear(
              ClearChatContextReq.builder()
                  .conversationID(conversationID[0])
                  .workflowID(workflowID)
                  .build());
    }
    client.shutdownExecutor();
  }
}
