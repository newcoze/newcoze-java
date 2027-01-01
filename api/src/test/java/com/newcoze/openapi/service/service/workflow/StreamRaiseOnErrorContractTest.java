package com.newcoze.openapi.service.service.workflow;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.newcoze.openapi.api.WorkflowChatAPI;
import com.newcoze.openapi.api.WorkflowRunAPI;
import com.newcoze.openapi.api.WorkflowRunHistoryAPI;
import com.newcoze.openapi.client.common.ChatEvent;
import com.newcoze.openapi.client.common.ChatEventType;
import com.newcoze.openapi.client.exception.NewcozeApiException;
import com.newcoze.openapi.client.workflows.chat.ChatInputMessage;
import com.newcoze.openapi.client.workflows.chat.WorkflowChatReq;
import com.newcoze.openapi.client.workflows.run.ResumeRunReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowReq;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEvent;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEventType;

import io.reactivex.subscribers.TestSubscriber;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.mock.Calls;

@SuppressWarnings("unchecked")
public class StreamRaiseOnErrorContractTest {

  @Mock private WorkflowRunAPI runAPI;
  @Mock private WorkflowRunHistoryAPI historyAPI;
  @Mock private WorkflowChatAPI chatAPI;

  private WorkflowRunService runService;
  private WorkflowChatService chatService;

  private static final String WF_SSE =
      "id: 0\nevent: Message\ndata: {\"content\":\"hello\"}\n\n"
          + "id: 1\nevent: Error\ndata: {\"error_code\":305000002,\"error_message\":\"node boom\",\"debug_url\":\"http://example.com/d?workflow_id=1006056&space_id=1000002&execute_id=123\"}\n\n"
          + "id: 2\nevent: Done\ndata: {}\n\n";

  private static final String CHAT_SSE =
      "event: conversation.message.delta\ndata: {\"content\":\"hi\"}\n\n"
          + "event: error\ndata: {\"code\":4001,\"msg\":\"chat node failed\",\"debug_url\":\"http://example.com/d\"}\n\n";

  private Response<ResponseBody> sseResponse(String body) {
    ResponseBody rb =
        ResponseBody.create(MediaType.parse("text/event-stream; charset=utf-8"), body);
    return Response.success(
        rb, Headers.of("Content-Type", "text/event-stream", "X-Log-ID", "sse-log-42"));
  }

  @BeforeEach
  public void setUp() {
    MockitoAnnotations.openMocks(this);
    runService = new WorkflowRunService(runAPI, historyAPI);
    chatService = new WorkflowChatService(chatAPI);
  }

  @Test
  public void testWorkflowStreamRaisesOnErrorByDefault() throws InterruptedException {
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(WF_SSE)));
    TestSubscriber<WorkflowEvent> ts = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build()).subscribe(ts);

    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertError(NewcozeApiException.class);
    ts.assertValueCount(1);
    ts.assertNotComplete();
    NewcozeApiException ex = (NewcozeApiException) ts.errors().get(0);
    assertEquals(305000002, ex.getCode());
    assertEquals("node boom", ex.getMsg());
    assertEquals("sse-log-42", ex.getLogID());
    assertTrue(ex.getMessage().contains("305000002"));
    assertTrue(ex.getMessage().contains("sse-log-42"));
  }

  @Test
  public void testWorkflowStreamRaiseOnErrorFalseEmitsErrorItem() throws InterruptedException {
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(WF_SSE)));
    TestSubscriber<WorkflowEvent> ts = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build(), false).subscribe(ts);

    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertNoErrors();
    ts.assertValueCount(3);
    ts.assertComplete();
    ts.assertValueAt(
        1,
        ev ->
            ev.getEvent() == WorkflowEventType.ERROR && ev.getError().getErrorCode() == 305000002);
  }

  @Test
  public void testWorkflowStreamResumeRaisesByDefaultAndCanDisable() throws InterruptedException {
    ResumeRunReq req =
        ResumeRunReq.builder()
            .workflowID("wf-1")
            .eventID("ev-1")
            .resumeData("ok")
            .interruptType(1)
            .build();
    when(runAPI.streamResume(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(WF_SSE)));

    TestSubscriber<WorkflowEvent> tsDefault = new TestSubscriber<>();
    runService.streamResume(req).subscribe(tsDefault);
    assertTrue(tsDefault.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsDefault.assertError(NewcozeApiException.class);
    assertEquals(305000002, ((NewcozeApiException) tsDefault.errors().get(0)).getCode());

    TestSubscriber<WorkflowEvent> tsOff = new TestSubscriber<>();
    runService.streamResume(req, false).subscribe(tsOff);
    assertTrue(tsOff.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsOff.assertNoErrors();
    tsOff.assertValueCount(3);
  }

  @Test
  public void testChatStreamRaisesOnErrorByDefaultAndCanDisable() throws InterruptedException {
    when(chatAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(CHAT_SSE)));
    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID("wf-chat")
            .message(ChatInputMessage.buildText("hi"))
            .build();

    TestSubscriber<ChatEvent> ts = new TestSubscriber<>();
    chatService.stream(req).subscribe(ts);
    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertError(NewcozeApiException.class);
    ts.assertValueCount(1);
    ts.assertNotComplete();
    NewcozeApiException ex = (NewcozeApiException) ts.errors().get(0);
    assertEquals(4001, ex.getCode());
    assertEquals("chat node failed", ex.getMsg());
    assertEquals("sse-log-42", ex.getLogID());

    TestSubscriber<ChatEvent> tsOff = new TestSubscriber<>();
    chatService.stream(req, false).subscribe(tsOff);
    assertTrue(tsOff.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsOff.assertNoErrors();
    tsOff.assertValueCount(2);
    tsOff.assertComplete();
    tsOff.assertValueAt(
        1,
        ev ->
            ev.getEvent() == ChatEventType.ERROR
                && ev.getError() != null
                && ev.getError().getCode() == 4001);
  }

  @Test
  public void testWorkflowErrorFrameWithoutIdUsesPayloadLogID() throws InterruptedException {
    String sse =
        "event: Error\ndata: {\"error_code\":305000009,\"error_message\":\"no id frame\",\"logid\":\"payload-log-77\",\"debug_url\":\"http://d\"}\n";
    ResponseBody rb = ResponseBody.create(MediaType.parse("text/event-stream"), sse);
    Response<ResponseBody> resp =
        Response.success(rb, Headers.of("Content-Type", "text/event-stream"));
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(resp));

    TestSubscriber<WorkflowEvent> ts = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build()).subscribe(ts);
    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertError(NewcozeApiException.class);
    NewcozeApiException ex = (NewcozeApiException) ts.errors().get(0);
    assertEquals(305000009, ex.getCode());
    assertEquals("no id frame", ex.getMsg());
    assertEquals("payload-log-77", ex.getLogID());

    TestSubscriber<WorkflowEvent> tsOff = new TestSubscriber<>();
    when(runAPI.stream(any(), any()))
        .thenAnswer(
            inv -> {
              ResponseBody rb2 = ResponseBody.create(MediaType.parse("text/event-stream"), sse);
              return Calls.response(
                  Response.success(rb2, Headers.of("Content-Type", "text/event-stream")));
            });
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build(), false).subscribe(tsOff);
    assertTrue(tsOff.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsOff.assertNoErrors();
    tsOff.assertValueCount(1);
    assertEquals("http://d", tsOff.values().get(0).getError().getDebugUrl());
  }

  @Test
  public void testChatRaiseOnErrorFalseContinuesToDoneAndPayloadLogID()
      throws InterruptedException {
    String sse =
        "event: error\ndata: {\"code\":4002,\"msg\":\"bad node\",\"logid\":\"chat-payload-lg\"}\n\n"
            + "event: done\ndata: {}\n\n";
    when(chatAPI.stream(any(), any()))
        .thenAnswer(
            inv ->
                Calls.response(
                    Response.success(
                        ResponseBody.create(MediaType.parse("text/event-stream"), sse),
                        Headers.of("Content-Type", "text/event-stream"))));
    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID("wf-chat")
            .message(ChatInputMessage.buildText("hi"))
            .build();

    TestSubscriber<ChatEvent> tsDefault = new TestSubscriber<>();
    chatService.stream(req).subscribe(tsDefault);
    assertTrue(tsDefault.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsDefault.assertError(NewcozeApiException.class);
    assertEquals("chat-payload-lg", ((NewcozeApiException) tsDefault.errors().get(0)).getLogID());

    TestSubscriber<ChatEvent> tsOff = new TestSubscriber<>();
    chatService.stream(req, false).subscribe(tsOff);
    assertTrue(tsOff.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsOff.assertNoErrors();
    tsOff.assertComplete();
    tsOff.assertValueCount(2);
    assertEquals(ChatEventType.ERROR, tsOff.values().get(0).getEvent());
    assertEquals(ChatEventType.DONE, tsOff.values().get(1).getEvent());
  }

  @Test
  public void testCallLevelOverloads() throws InterruptedException {
    Call<ResponseBody> okCall = mock(Call.class);
    when(okCall.clone()).thenReturn(okCall);
    Call<ResponseBody> call = Calls.response(sseResponse(WF_SSE));
    TestSubscriber<WorkflowEvent> ts = new TestSubscriber<>();
    WorkflowRunService.stream(call, false).subscribe(ts);
    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertNoErrors();
    ts.assertValueCount(3);
  }

  @Test
  public void testNullJsonErrorDataAndZeroCodeNormalization() throws InterruptedException {
    String wfNullSse = "event: Error\ndata: null\n\n";
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(wfNullSse)));

    TestSubscriber<WorkflowEvent> wfTs = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build()).subscribe(wfTs);
    assertTrue(wfTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    wfTs.assertError(NewcozeApiException.class);
    NewcozeApiException wfEx = (NewcozeApiException) wfTs.errors().get(0);
    assertEquals(-1, wfEx.getCode());

    String chatNullSse = "event: error\ndata: null\n\n";
    when(chatAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(chatNullSse)));
    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID("wf-chat")
            .message(ChatInputMessage.buildText("hi"))
            .build();
    TestSubscriber<ChatEvent> chatNullTs = new TestSubscriber<>();
    chatService.stream(req).subscribe(chatNullTs);
    assertTrue(chatNullTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    chatNullTs.assertError(NewcozeApiException.class);
    assertEquals(-1, ((NewcozeApiException) chatNullTs.errors().get(0)).getCode());

    String chatZeroSse = "event: error\ndata: {\"code\":0,\"msg\":\"\"}\n\n";
    when(chatAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(chatZeroSse)));
    TestSubscriber<ChatEvent> chatZeroTs = new TestSubscriber<>();
    chatService.stream(req).subscribe(chatZeroTs);
    assertTrue(chatZeroTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    chatZeroTs.assertError(NewcozeApiException.class);
    NewcozeApiException chatZeroEx = (NewcozeApiException) chatZeroTs.errors().get(0);
    assertEquals(-1, chatZeroEx.getCode());
    assertEquals("chat stream failed with error event", chatZeroEx.getMsg());
  }

  @Test
  public void testSseBlockAccumulationWithCommentsAndOutOfOrderFields()
      throws InterruptedException {
    String wfSse =
        ": keepalive\n\nretry: 3000\nevent: Message\nid: 7\ndata: {\"content\":\"ok\"}\n\n"
            + "event: Done\ndata: {}\n\n";
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(wfSse)));
    TestSubscriber<WorkflowEvent> wfTs = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build()).subscribe(wfTs);
    assertTrue(wfTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    wfTs.assertNoErrors();
    wfTs.assertComplete();
    wfTs.assertValueCount(2);
    assertEquals(7, wfTs.values().get(0).getId());
    assertEquals("ok", wfTs.values().get(0).getMessage().getContent());

    String chatSse =
        ": comment\nid: 5\nevent: conversation.message.delta\ndata: {\"content\":\"hello\"}\n\n"
            + "event: done\ndata: {}\n\n";
    when(chatAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(chatSse)));
    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID("wf-chat")
            .message(ChatInputMessage.buildText("hi"))
            .build();
    TestSubscriber<ChatEvent> chatTs = new TestSubscriber<>();
    chatService.stream(req).subscribe(chatTs);
    assertTrue(chatTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    chatTs.assertNoErrors();
    chatTs.assertComplete();
    chatTs.assertValueCount(2);
    assertEquals("hello", chatTs.values().get(0).getMessage().getContent());
  }

  @Test
  public void testNullResponseBodyCompletesCleanly() throws InterruptedException {
    Response<ResponseBody> nullBodyResp = Response.success(null);
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(nullBodyResp));
    TestSubscriber<WorkflowEvent> ts = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build()).subscribe(ts);
    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertNoErrors();
    ts.assertComplete();
    ts.assertNoValues();
  }

  @Test
  public void testWorkflowLowercaseErrorEventAndCodeMsgAliases() throws InterruptedException {
    String sse =
        "event: message\ndata: {\"content\":\"part\"}\n\n"
            + "event: error\ndata: {\"code\":\"4100\",\"msg\":\"bad\"}\n\n"
            + "event: done\ndata: {}\n\n";
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(sse)));

    TestSubscriber<WorkflowEvent> ts = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build()).subscribe(ts);
    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertError(NewcozeApiException.class);
    ts.assertValueCount(1);
    assertEquals(WorkflowEventType.MESSAGE, ts.values().get(0).getEvent());
    NewcozeApiException ex = (NewcozeApiException) ts.errors().get(0);
    assertEquals(4100, ex.getCode());
    assertEquals("bad", ex.getMsg());

    String sseDetail =
        "event: error\ndata: {\"code\":\"4101\",\"message\":\"bad detail\",\"detail\":{\"logid\":\"det-log-9\"},\"debug_url\":\"http://d/1\"}\n\n";
    when(runAPI.stream(any(), any()))
        .thenAnswer(
            inv ->
                Calls.response(
                    Response.success(
                        ResponseBody.create(MediaType.parse("text/event-stream"), sseDetail),
                        Headers.of("Content-Type", "text/event-stream"))));

    TestSubscriber<WorkflowEvent> tsDetail = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build()).subscribe(tsDetail);
    assertTrue(tsDetail.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsDetail.assertError(NewcozeApiException.class);
    NewcozeApiException ex2 = (NewcozeApiException) tsDetail.errors().get(0);
    assertEquals(4101, ex2.getCode());
    assertEquals("bad detail", ex2.getMsg());
    assertEquals("det-log-9", ex2.getLogID());

    TestSubscriber<WorkflowEvent> tsOff = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build(), false).subscribe(tsOff);
    assertTrue(tsOff.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsOff.assertNoErrors();
    tsOff.assertValueCount(1);
    assertEquals(WorkflowEventType.ERROR, tsOff.values().get(0).getEvent());
    assertEquals(4101, tsOff.values().get(0).getError().getErrorCode());
    assertEquals("bad detail", tsOff.values().get(0).getError().getErrorMessage());
    assertEquals("det-log-9", tsOff.values().get(0).getError().getLogid());
    assertEquals("http://d/1", tsOff.values().get(0).getError().getDebugUrl());
  }

  @Test
  public void testChatCaseInsensitiveErrorEvent() throws InterruptedException {
    String sse = "event: ERROR\ndata: {\"code\":4102,\"msg\":\"upper err\"}\n\n";
    when(chatAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(sse)));
    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID("wf-chat")
            .message(ChatInputMessage.buildText("hi"))
            .build();
    TestSubscriber<ChatEvent> ts = new TestSubscriber<>();
    chatService.stream(req).subscribe(ts);
    assertTrue(ts.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts.assertError(NewcozeApiException.class);
    NewcozeApiException ex = (NewcozeApiException) ts.errors().get(0);
    assertEquals(4102, ex.getCode());
    assertEquals("upper err", ex.getMsg());
  }

  @Test
  public void testChatErrorEventStringCodeAliasesAndDetailLogID() throws InterruptedException {
    String sse1 =
        "event: error\ndata: {\"code\":\"4100\",\"message\":\"chat string code\",\"detail\":{\"logid\":\"chat-det-log\"}}\n\n";
    when(chatAPI.stream(any(), any()))
        .thenAnswer(
            inv ->
                Calls.response(
                    Response.success(
                        ResponseBody.create(MediaType.parse("text/event-stream"), sse1),
                        Headers.of("Content-Type", "text/event-stream"))));
    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID("wf-chat")
            .message(ChatInputMessage.buildText("hi"))
            .build();

    TestSubscriber<ChatEvent> ts1 = new TestSubscriber<>();
    chatService.stream(req).subscribe(ts1);
    assertTrue(ts1.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts1.assertError(NewcozeApiException.class);
    NewcozeApiException ex1 = (NewcozeApiException) ts1.errors().get(0);
    assertEquals(4100, ex1.getCode());
    assertEquals("chat string code", ex1.getMsg());
    assertEquals("chat-det-log", ex1.getLogID());

    String sse2 =
        "event: error\ndata: {\"error_code\":\"4200\",\"error_message\":\"chat str error_code\",\"logid\":\"chat-top-log\",\"debug_url\":\"http://d/c\"}\n\n";
    when(chatAPI.stream(any(), any()))
        .thenAnswer(
            inv ->
                Calls.response(
                    Response.success(
                        ResponseBody.create(MediaType.parse("text/event-stream"), sse2),
                        Headers.of("Content-Type", "text/event-stream"))));

    TestSubscriber<ChatEvent> ts2 = new TestSubscriber<>();
    chatService.stream(req).subscribe(ts2);
    assertTrue(ts2.awaitTerminalEvent(5, TimeUnit.SECONDS));
    ts2.assertError(NewcozeApiException.class);
    NewcozeApiException ex2 = (NewcozeApiException) ts2.errors().get(0);
    assertEquals(4200, ex2.getCode());
    assertEquals("chat str error_code", ex2.getMsg());
    assertEquals("chat-top-log", ex2.getLogID());

    TestSubscriber<ChatEvent> tsOff = new TestSubscriber<>();
    chatService.stream(req, false).subscribe(tsOff);
    assertTrue(tsOff.awaitTerminalEvent(5, TimeUnit.SECONDS));
    tsOff.assertNoErrors();
    tsOff.assertValueCount(1);
    assertEquals(ChatEventType.ERROR, tsOff.values().get(0).getEvent());
    assertEquals(4200, tsOff.values().get(0).getError().getCode());
    assertEquals("chat str error_code", tsOff.values().get(0).getError().getMsg());
    assertEquals("chat-top-log", tsOff.values().get(0).getError().getLogid());
    assertEquals("http://d/c", tsOff.values().get(0).getError().getDebugUrl());
  }

  @Test
  public void testRaiseOnErrorFalseNormalizesZeroErrorCodeToMinusOne()
      throws InterruptedException {
    String wfNullSse = "event: Error\ndata: null\n\n";
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(wfNullSse)));
    TestSubscriber<WorkflowEvent> wfNullTs = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build(), false).subscribe(wfNullTs);
    assertTrue(wfNullTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    wfNullTs.assertNoErrors();
    wfNullTs.assertValueCount(1);
    assertEquals(WorkflowEventType.ERROR, wfNullTs.values().get(0).getEvent());
    assertEquals(-1, wfNullTs.values().get(0).getError().getErrorCode());

    String wfZeroSse = "event: Error\ndata: {\"error_code\":0,\"error_message\":\"zero\"}\n\n";
    when(runAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(wfZeroSse)));
    TestSubscriber<WorkflowEvent> wfZeroTs = new TestSubscriber<>();
    runService.stream(RunWorkflowReq.builder().workflowID("wf-1").build(), false).subscribe(wfZeroTs);
    assertTrue(wfZeroTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    wfZeroTs.assertNoErrors();
    wfZeroTs.assertValueCount(1);
    assertEquals(-1, wfZeroTs.values().get(0).getError().getErrorCode());
    assertEquals("zero", wfZeroTs.values().get(0).getError().getErrorMessage());

    WorkflowChatReq req =
        WorkflowChatReq.builder()
            .workflowID("wf-chat")
            .message(ChatInputMessage.buildText("hi"))
            .build();

    String chatNullSse = "event: error\ndata: null\n\n";
    when(chatAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(chatNullSse)));
    TestSubscriber<ChatEvent> chatNullTs = new TestSubscriber<>();
    chatService.stream(req, false).subscribe(chatNullTs);
    assertTrue(chatNullTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    chatNullTs.assertNoErrors();
    chatNullTs.assertValueCount(1);
    assertEquals(ChatEventType.ERROR, chatNullTs.values().get(0).getEvent());
    assertEquals(-1, chatNullTs.values().get(0).getError().getCode());

    String chatZeroSse = "event: error\ndata: {\"code\":0,\"msg\":\"zero\"}\n\n";
    when(chatAPI.stream(any(), any())).thenAnswer(inv -> Calls.response(sseResponse(chatZeroSse)));
    TestSubscriber<ChatEvent> chatZeroTs = new TestSubscriber<>();
    chatService.stream(req, false).subscribe(chatZeroTs);
    assertTrue(chatZeroTs.awaitTerminalEvent(5, TimeUnit.SECONDS));
    chatZeroTs.assertNoErrors();
    chatZeroTs.assertValueCount(1);
    assertEquals(-1, chatZeroTs.values().get(0).getError().getCode());
    assertEquals("zero", chatZeroTs.values().get(0).getError().getMsg());
  }

  @Test
  public void testRunWorkflowReqGetParametersAsMapHelper() {
    java.util.Map<String, Object> params = java.util.Collections.singletonMap("k", "v");
    RunWorkflowReq mapReq =
        RunWorkflowReq.builder().workflowID("wf-1").parameters(params).build();
    assertSame(params, mapReq.getParametersAsMap());
    String json = com.newcoze.openapi.service.utils.Utils.toJson(mapReq);
    assertFalse(json.contains("parametersAsMap"));

    RunWorkflowReq strReq =
        RunWorkflowReq.builder().workflowID("wf-1").parameters("{\"k\":\"v\"}").build();
    assertNull(strReq.getParametersAsMap());

    RunWorkflowReq nullReq = RunWorkflowReq.builder().workflowID("wf-1").build();
    assertNull(nullReq.getParametersAsMap());
  }
}
