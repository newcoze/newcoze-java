package com.newcoze.openapi.service.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newcoze.openapi.client.common.BaseResp;
import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.exception.NewcozeApiException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class Utils {
  public static final String LOG_HEADER = "x-log-id";

  private static ObjectMapper defaultObjectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    return mapper;
  }

  private static final class MapperHolder {
    static final ObjectMapper mapper = defaultObjectMapper();
  }

  public static ObjectMapper getMapper() {
    return MapperHolder.mapper;
  }

  public static <T> T execute(Call<T> call) {
    try {
      Response<T> response = call.execute();
      if (!response.isSuccessful()) {
        ResponseBody errorBody = response.errorBody();
        String errText = errorBody != null ? errorBody.string() : "";
        throw parseHttpErrorException(response.code(), errText, getLogID(response));
      }
      T body = response.body();

      // 处理不同类型的响应
      String logID = getLogID(response);
      if (body instanceof BaseResponse) {
        BaseResponse<?> baseResponse = (BaseResponse<?>) body;
        if ((logID == null || logID.isEmpty())
            && baseResponse.getDetail() != null
            && baseResponse.getDetail().getLogID() != null) {
          logID = baseResponse.getDetail().getLogID();
        }
        baseResponse.setLogID(logID);

        if (baseResponse.getData() instanceof BaseResp) {
          BaseResp baseResp = (BaseResp) baseResponse.getData();
          baseResp.setLogID(logID);
        }
        checkBusinessCode(baseResponse.getCode(), baseResponse.getMsg(), logID);
      } else if (body instanceof BaseResp) {
        BaseResp baseResp = (BaseResp) body;
        baseResp.setLogID(logID);
        checkBusinessCode(baseResp.getCode(), baseResp.getMsg(), logID);
      }

      return body;
    } catch (NewcozeApiException e) {
      throw e;
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * The OpenAPI contract reports business failures with `code != 0` inside an HTTP 200 response, so
   * the code has to be checked explicitly instead of relying on the HTTP status.
   */
  private static void checkBusinessCode(Integer code, String msg, String logID) {
    if (code != null && code != 0) {
      throw new NewcozeApiException(code, msg, logID);
    }
  }

  public static String getLogID(Response<?> response) {
    if (response == null || response.raw() == null) {
      return null;
    }
    return response.raw().headers().get(LOG_HEADER);
  }

  /**
   * Builds a {@link NewcozeApiException} from a non-2xx HTTP response body, shared by non-streaming
   * and streaming error paths. A valid JSON envelope carrying both `code` and `msg` keeps its
   * business code (falling back to the HTTP status only when `code` is not numeric) and clean
   * message string; otherwise it falls back to the HTTP status code and a truncated plain-text
   * snippet.
   */
  public static NewcozeApiException parseHttpErrorException(
      int httpStatus, String body, String headerLogID) {
    Integer code = null;
    String msg = null;
    String detailLogID = null;
    boolean parsedEnvelope = false;

    if (body != null && !body.trim().isEmpty()) {
      try {
        JsonNode root = getMapper().readTree(body);
        if (root != null
            && root.isObject()
            && (root.has("code")
                || root.has("error_code")
                || root.has("msg")
                || root.has("error_msg"))) {
          parsedEnvelope = true;
          JsonNode codeNode = root.has("code") ? root.get("code") : root.get("error_code");
          int parsedCode = (codeNode != null && codeNode.isNumber()) ? codeNode.asInt() : 0;
          if (parsedCode == 0 && root.has("code") && root.has("error_code")) {
            JsonNode altCodeNode = root.get("error_code");
            if (altCodeNode != null && altCodeNode.isNumber()) {
              parsedCode = altCodeNode.asInt();
            }
          }
          code = parsedCode != 0 ? Integer.valueOf(parsedCode) : Integer.valueOf(httpStatus);

          JsonNode msgNode = root.has("msg") ? root.get("msg") : root.get("error_msg");
          if (msgNode != null && !msgNode.isNull()) {
            msg = msgNode.asText();
          }
          if ((msg == null || msg.isEmpty()) && root.has("error_msg")) {
            JsonNode altMsgNode = root.get("error_msg");
            if (altMsgNode != null && !altMsgNode.isNull()) {
              msg = altMsgNode.asText();
            }
          }
          if (msg == null) {
            msg = "";
          }

          JsonNode detail = root.get("detail");
          if (detail != null && detail.isObject()) {
            JsonNode logNode = detail.get("logid");
            if (logNode != null && logNode.isTextual()) {
              detailLogID = logNode.asText();
            }
          }
        }
      } catch (Exception ignored) {
        // Not valid JSON: fall back below.
      }
    }

    if (!parsedEnvelope) {
      code = Integer.valueOf(httpStatus);
      msg = safeErrorSnippet(body);
    }
    String logID = (headerLogID != null && !headerLogID.isEmpty()) ? headerLogID : detailLogID;
    return new NewcozeApiException(code.intValue(), msg, logID);
  }

  private static String safeErrorSnippet(String body) {
    if (body == null || body.trim().isEmpty()) {
      return "http exception";
    }
    String trimmed = body.trim();
    if (trimmed.length() > 512) {
      return trimmed.substring(0, 512);
    }
    return trimmed;
  }

  public static String toJson(Object obj) {
    try {
      return getMapper().writeValueAsString(obj);
    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to convert object to JSON string", e);
    }
  }

  public static <T> T fromJson(String json, Class<T> clazz) {
    try {
      return getMapper().readValue(json, clazz);
    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to parse object from JSON string", e);
    }
  }
}
