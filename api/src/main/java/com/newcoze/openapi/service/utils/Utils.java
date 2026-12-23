package com.newcoze.openapi.service.utils;

import com.newcoze.openapi.client.common.BaseResp;
import com.newcoze.openapi.client.common.BaseResponse;
import com.newcoze.openapi.client.exception.NewcozeApiException;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import retrofit2.Call;
import retrofit2.HttpException;
import retrofit2.Response;

public class Utils {
  public static final String LOG_HEADER = "x-tt-logid";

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
        throw new HttpException(response);
      }
      T body = response.body();

      // 处理不同类型的响应
      String logID = getLogID(response);
      if (body instanceof BaseResponse) {
        BaseResponse<?> baseResponse = (BaseResponse<?>) body;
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
    return response.raw().headers().get(LOG_HEADER);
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
