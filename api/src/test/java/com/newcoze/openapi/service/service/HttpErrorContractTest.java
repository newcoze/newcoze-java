package com.newcoze.openapi.service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.exception.NewcozeApiException;
import com.newcoze.openapi.service.service.common.ChatStream;
import com.newcoze.openapi.service.utils.Utils;

import io.reactivex.subscribers.TestSubscriber;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.mock.Calls;

@SuppressWarnings("unchecked")
public class HttpErrorContractTest {

  private Response<BaseResponse<String>> errorResponse(
      int httpStatus, String body, String headerLogId) {
    Request request =
        new Request.Builder().url("https://api.test.com/v1/datasets/retrieval").build();
    okhttp3.Response.Builder rawBuilder =
        new okhttp3.Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(httpStatus)
            .message("error");
    if (headerLogId != null) {
      rawBuilder.header("X-Log-ID", headerLogId);
    }
    return Response.error(
        ResponseBody.create(MediaType.parse("application/json"), body), rawBuilder.build());
  }

  @Test
  public void testHttp400BusinessCodeParsedInAdapterAndUtils() throws IOException {
    String json =
        "{\"code\":105000000,\"msg\":\"invalid parameter : retrieval_setting.top_k must be in 1..50\","
            + "\"detail\":{\"logid\":\"detail-log-400\"}}";
    Response<BaseResponse<String>> resp = errorResponse(400, json, null);

    Call<BaseResponse<String>> call1 = mock(Call.class);
    when(call1.execute()).thenReturn(resp);
    APIResponseCallAdapter<BaseResponse<String>> adapter =
        new APIResponseCallAdapter<BaseResponse<String>>(BaseResponse.class);

    NewcozeApiException e1 =
        assertThrows(NewcozeApiException.class, () -> adapter.adapt(call1).execute());
    assertEquals(105000000, e1.getCode());
    assertEquals("invalid parameter : retrieval_setting.top_k must be in 1..50", e1.getMsg());
    assertEquals("detail-log-400", e1.getLogID());
    assertTrue(e1.getMessage().contains("105000000"));
    assertTrue(e1.getMessage().contains("invalid parameter"));
    assertTrue(e1.getMessage().contains("detail-log-400"));

    Call<BaseResponse<String>> call2 = mock(Call.class);
    when(call2.execute()).thenReturn(errorResponse(400, json, null));
    NewcozeApiException e2 = assertThrows(NewcozeApiException.class, () -> Utils.execute(call2));
    assertEquals(105000000, e2.getCode());
    assertEquals("invalid parameter : retrieval_setting.top_k must be in 1..50", e2.getMsg());
  }

  @Test
  public void testHttp404BusinessCodeAndHeaderLogId() throws IOException {
    String json =
        "{\"code\":105000011,\"msg\":\"knowledge not exist: dataset not found\","
            + "\"detail\":{\"logid\":\"detail-log-404\"},\"error_code\":2001}";
    Response<BaseResponse<String>> resp = errorResponse(404, json, "header-log-404");
    Call<BaseResponse<String>> call = mock(Call.class);
    when(call.execute()).thenReturn(resp);

    APIResponseCallAdapter<BaseResponse<String>> adapter =
        new APIResponseCallAdapter<BaseResponse<String>>(BaseResponse.class);
    NewcozeApiException ex =
        assertThrows(NewcozeApiException.class, () -> adapter.adapt(call).execute());
    assertEquals(105000011, ex.getCode());
    assertEquals("knowledge not exist: dataset not found", ex.getMsg());
    assertEquals("header-log-404", ex.getLogID());
    assertTrue(ex.getMessage().contains("105000011"));
    assertTrue(ex.getMessage().contains("knowledge not exist: dataset not found"));
    assertTrue(ex.getMessage().contains("header-log-404"));
  }

  @Test
  public void testHttp401CleanMsgNotRawJson() throws IOException {
    String json =
        "{\"code\":401,\"msg\":\"invalid, disabled, or expired API key\",\"detail\":{\"logid\":\"lg401\"}}";
    Call<BaseResponse<String>> call = mock(Call.class);
    when(call.execute()).thenReturn(errorResponse(401, json, null));

    NewcozeApiException ex =
        assertThrows(
            NewcozeApiException.class,
            () ->
                new APIResponseCallAdapter<BaseResponse<String>>(BaseResponse.class)
                    .adapt(call)
                    .execute());
    assertEquals(401, ex.getCode());
    assertEquals("invalid, disabled, or expired API key", ex.getMsg());
    assertFalse(ex.getMsg().startsWith("{"));
    assertEquals("lg401", ex.getLogID());
  }

  @Test
  public void testNullCodeFallsBackToHttpStatusAndNonJsonTruncated() throws IOException {
    Call<BaseResponse<String>> nullCodeCall = mock(Call.class);
    when(nullCodeCall.execute())
        .thenReturn(errorResponse(400, "{\"code\":null,\"msg\":\"bad field\"}", null));
    NewcozeApiException eNull =
        assertThrows(
            NewcozeApiException.class,
            () ->
                new APIResponseCallAdapter<BaseResponse<String>>(BaseResponse.class)
                    .adapt(nullCodeCall)
                    .execute());
    assertEquals(400, eNull.getCode());
    assertEquals("bad field", eNull.getMsg());

    StringBuilder sb = new StringBuilder("gateway failure ");
    for (int i = 0; i < 200; i++) {
      sb.append("abcdefgh");
    }
    Call<BaseResponse<String>> plainCall = mock(Call.class);
    when(plainCall.execute()).thenReturn(errorResponse(502, sb.toString(), "lg502"));
    NewcozeApiException ePlain =
        assertThrows(
            NewcozeApiException.class,
            () ->
                new APIResponseCallAdapter<BaseResponse<String>>(BaseResponse.class)
                    .adapt(plainCall)
                    .execute());
    assertEquals(502, ePlain.getCode());
    assertNotNull(ePlain.getMsg());
    assertTrue(ePlain.getMsg().length() <= 512);
    assertTrue(ePlain.getMsg().startsWith("gateway failure"));
    assertEquals("lg502", ePlain.getLogID());
    assertTrue(ePlain.getMessage().contains("502"));
  }

  @Test
  public void testStreamingNon2xxAlsoParsesBusinessJsonEnvelope() throws InterruptedException {
    String json =
        "{\"code\":105000011,\"msg\":\"knowledge not exist\",\"detail\":{\"logid\":\"stream-detail-lg\"}}";
    ResponseBody errBody = ResponseBody.create(MediaType.parse("application/json"), json);
    Headers headers = new Headers.Builder().build();
    Response<ResponseBody> errorResp =
        Response.error(
            errBody,
            new okhttp3.Response.Builder()
                .request(
                    new Request.Builder().url("https://api.test.com/v1/workflows/chat").build())
                .protocol(Protocol.HTTP_1_1)
                .code(404)
                .message("Not Found")
                .headers(headers)
                .build());

    TestSubscriber<com.newcoze.openapi.client.common.ChatEvent> ts = new TestSubscriber<>();
    ChatStream.stream(Calls.response(errorResp)).subscribe(ts);
    assertTrue(ts.awaitTerminalEvent(5, java.util.concurrent.TimeUnit.SECONDS));
    ts.assertError(NewcozeApiException.class);
    ts.assertNoValues();
    NewcozeApiException ex = (NewcozeApiException) ts.errors().get(0);
    assertEquals(105000011, ex.getCode());
    assertEquals("knowledge not exist", ex.getMsg());
    assertEquals("stream-detail-lg", ex.getLogID());
  }

  @Test
  public void testParseHttpErrorCodeZeroMissingMsgAndAliases() {
    NewcozeApiException zeroCode =
        Utils.parseHttpErrorException(400, "{\"code\":0,\"msg\":\"bad request\"}", "lg-zero");
    assertEquals(400, zeroCode.getCode());
    assertEquals("bad request", zeroCode.getMsg());
    assertEquals("lg-zero", zeroCode.getLogID());

    NewcozeApiException noMsg =
        Utils.parseHttpErrorException(400, "{\"code\":4001}", null);
    assertEquals(4001, noMsg.getCode());
    assertEquals("", noMsg.getMsg());

    NewcozeApiException alias =
        Utils.parseHttpErrorException(
            422, "{\"error_code\":2001,\"error_msg\":\"alias error\",\"detail\":{\"logid\":\"lg-alias\"}}", null);
    assertEquals(2001, alias.getCode());
    assertEquals("alias error", alias.getMsg());
    assertEquals("lg-alias", alias.getLogID());

    NewcozeApiException stringCodeMessage =
        Utils.parseHttpErrorException(
            400,
            "{\"code\":\"4100\",\"message\":\"string code msg\",\"detail\":{\"logid\":\"lg-str-1\"}}",
            null);
    assertEquals(4100, stringCodeMessage.getCode());
    assertEquals("string code msg", stringCodeMessage.getMsg());
    assertEquals("lg-str-1", stringCodeMessage.getLogID());

    NewcozeApiException stringErrorCodeErrorMessage =
        Utils.parseHttpErrorException(
            422,
            "{\"error_code\":\"4201\",\"error_message\":\"str error_message\",\"logid\":\"lg-str-2\"}",
            null);
    assertEquals(4201, stringErrorCodeErrorMessage.getCode());
    assertEquals("str error_message", stringErrorCodeErrorMessage.getMsg());
    assertEquals("lg-str-2", stringErrorCodeErrorMessage.getLogID());
  }

  @Test
  public void testNonEnvelopeJsonStillExtractsDetailAndTopLevelLogId() {
    String detailOnly = "{\"detail\":{\"logid\":\"det-99\"},\"foo\":\"bar\"}";
    NewcozeApiException exDetail = Utils.parseHttpErrorException(502, detailOnly, null);
    assertEquals(502, exDetail.getCode());
    assertEquals(detailOnly, exDetail.getMsg());
    assertEquals("det-99", exDetail.getLogID());

    String topLevel = "{\"logid\":\"top-99\",\"foo\":\"bar\"}";
    NewcozeApiException exTop = Utils.parseHttpErrorException(503, topLevel, "");
    assertEquals(503, exTop.getCode());
    assertEquals(topLevel, exTop.getMsg());
    assertEquals("top-99", exTop.getLogID());

    NewcozeApiException exHeaderWins =
        Utils.parseHttpErrorException(502, detailOnly, "hdr-log-1");
    assertEquals(502, exHeaderWins.getCode());
    assertEquals("hdr-log-1", exHeaderWins.getLogID());
  }
}
