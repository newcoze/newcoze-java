package com.newcoze.openapi.service.service.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.exception.NewcozeApiException;
import com.newcoze.openapi.service.utils.Utils;

import io.reactivex.FlowableEmitter;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public abstract class AbstractEventCallback<T> implements Callback<ResponseBody> {
  private static final ObjectMapper mapper = Utils.getMapper();
  private static final Logger logger = NewcozeLoggerFactory.getLogger();

  private final ExecutorService backgroundExecutor;
  protected FlowableEmitter<T> emitter;

  public AbstractEventCallback(FlowableEmitter<T> emitter) {
    this.emitter = emitter;
    this.backgroundExecutor = Executors.newSingleThreadExecutor();

    emitter.setCancellable(backgroundExecutor::shutdownNow);
  }

  @Override
  public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
    // 将整个处理过程移到后台线程
    backgroundExecutor.execute(
        () -> {
          BufferedReader reader = null;

          try {
            String logID = Utils.getLogID(response);
            if (!response.isSuccessful()) {
              logger.warn("HTTP error: " + response.code() + " " + response.message());
              ResponseBody errorBody = response.errorBody();
              String errStr = errorBody != null ? errorBody.string() : "";
              NewcozeApiException exception =
                  Utils.parseHttpErrorException(response.code(), errStr, logID);
              emitter.onError(exception);
              return;
            }

            ResponseBody body = response.body();
            if (body == null) {
              emitter.onComplete();
              return;
            }

            // 检查 response body 是否为 BaseResponse 格式
            String contentType = response.headers().get("Content-Type");
            if (contentType != null && contentType.contains("application/json")) {
              String respStr = body.string();
              try {
                BaseResponse<?> baseResp = mapper.readValue(respStr, BaseResponse.class);
                if (baseResp.getCode() != null && baseResp.getCode() != 0) {
                  logger.warn("API error: {} {}", baseResp.getCode(), baseResp.getMsg());
                  String bizLogID =
                      (logID != null && !logID.isEmpty())
                          ? logID
                          : (baseResp.getDetail() != null ? baseResp.getDetail().getLogID() : null);
                  NewcozeApiException exception =
                      new NewcozeApiException(baseResp.getCode(), baseResp.getMsg(), bizLogID);
                  emitter.onError(exception);
                  return;
                }
                emitter.onComplete();
                return;
              } catch (Exception e) {
                logger.error("Failed to parse JSON response: {}", respStr, e);
                NewcozeApiException exception =
                    new NewcozeApiException(
                        -1, "Failed to parse JSON response: " + e.getMessage(), logID);
                emitter.onError(exception);
                return;
              }
            }

            InputStream in = body.byteStream();
            reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;

            while (!emitter.isCancelled() && (line = reader.readLine()) != null) {
              if (processLine(line, reader, logID)) {
                break;
              }
            }

            emitter.onComplete();

          } catch (Throwable t) {
            onFailure(call, t);
          } finally {
            if (reader != null) {
              try {
                reader.close();
              } catch (IOException e) {
                // do nothing
              }
            }
            if (response.body() != null) {
              response.body().close();
            }
          }
        });
  }

  protected Map<String, String> readEventBlock(String firstLine, BufferedReader reader)
      throws IOException {
    Map<String, String> fields = new HashMap<>();
    StringBuilder dataBuilder = new StringBuilder();
    boolean hasData = false;

    String current = firstLine;
    while (current != null && !current.isEmpty()) {
      if (!current.startsWith(":")) {
        if (current.startsWith("id:")) {
          fields.put("id", current.substring(3).trim());
        } else if (current.startsWith("event:")) {
          fields.put("event", current.substring(6).trim());
        } else if (current.startsWith("data:")) {
          if (hasData) {
            dataBuilder.append('\n');
          }
          dataBuilder.append(current.substring(5).trim());
          hasData = true;
        }
      }
      current = reader.readLine();
    }

    if (hasData) {
      fields.put("data", dataBuilder.toString());
    }
    return fields;
  }

  protected abstract boolean processLine(String line, BufferedReader reader, String logID)
      throws IOException;

  @Override
  public void onFailure(Call<ResponseBody> call, Throwable t) {
    try {
      emitter.onError(t);
    } finally {
      backgroundExecutor.shutdown();
    }
  }
}
