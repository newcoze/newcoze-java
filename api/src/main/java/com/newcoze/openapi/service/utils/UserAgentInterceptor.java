package com.newcoze.openapi.service.utils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class UserAgentInterceptor implements Interceptor {

  @Override
  public Response intercept(Chain chain) throws IOException {
    Request request =
        chain
            .request()
            .newBuilder()
            .addHeader("User-Agent", getUserAgent())
            .addHeader("X-Newcoze-Client-User-Agent", getNewcozeClientUserAgent())
            .build();
    return chain.proceed(request);
  }

  public static final String VERSION = VersionUtils.getVersion();
  private static final ObjectMapper objectMapper = new ObjectMapper();

  /** 获取操作系统版本 */
  private static String getOsVersion() {
    String osName = System.getProperty("os.name").toLowerCase();
    String osVersion;

    if (osName.contains("mac")) {
      osVersion = System.getProperty("os.version");
    } else if (osName.contains("windows")) {
      osVersion = System.getProperty("os.version");
    } else if (osName.contains("linux")) {
      osVersion = System.getProperty("os.version");
    } else {
      osVersion = System.getProperty("os.version");
    }

    return osVersion;
  }

  /** 获取用户代理字符串 */
  private static String getUserAgent() {
    String javaVersion = System.getProperty("java.version");
    String osName = System.getProperty("os.name").toLowerCase();
    String osVersion = getOsVersion();

    return String.format("newcozejava/%s java/%s %s/%s", VERSION, javaVersion, osName, osVersion)
        .toLowerCase();
  }

  /** 获取 Newcoze 客户端用户代理 JSON */
  private static String getNewcozeClientUserAgent() {
    try {
      Map<String, String> ua = new HashMap<>();
      ua.put("version", VERSION);
      ua.put("lang", "java");
      ua.put("lang_version", System.getProperty("java.version"));
      ua.put("os_name", System.getProperty("os.name").toLowerCase());
      ua.put("os_version", getOsVersion());
      return objectMapper.writeValueAsString(ua);
    } catch (Exception e) {
    }
    return "";
  }
}
