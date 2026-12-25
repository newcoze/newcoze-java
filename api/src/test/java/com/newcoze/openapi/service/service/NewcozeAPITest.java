package com.newcoze.openapi.service.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import com.newcoze.openapi.service.auth.Auth;

import okhttp3.OkHttpClient;

public class NewcozeAPITest {

  private static final String BASE_URL = "https://custom.newcoze.test";

  @Mock private Auth auth;

  @Mock private Logger logger;

  @BeforeEach
  public void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  public void testBuildWithBaseUrl() {
    NewcozeAPI api = new NewcozeAPI.Builder().auth(auth).baseURL(BASE_URL).build();

    assertNotNull(api);
    assertNotNull(api.datasets());
    assertNotNull(api.workflows());
    assertNotNull(api.workflows().runs());
    assertNotNull(api.workflows().runs().histories());
    assertNotNull(api.workflows().chat());
  }

  @Test
  public void testBuildWithCustomSettings() {
    String customBaseUrl = BASE_URL;
    int customReadTimeout = 10000;
    int customConnectTimeout = 8000;

    NewcozeAPI api =
        new NewcozeAPI.Builder()
            .auth(auth)
            .baseURL(customBaseUrl)
            .readTimeout(customReadTimeout)
            .connectTimeout(customConnectTimeout)
            .logger(logger)
            .build();

    assertNotNull(api);
  }

  @Test
  void testBuildWithoutAuth() {
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          new NewcozeAPI.Builder().build();
        });
  }

  @Test
  void testBuildWithoutBaseUrl() {
    // The SDK does not embed any endpoint: baseURL has to be set explicitly.
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          new NewcozeAPI.Builder().auth(auth).build();
        });
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          new NewcozeAPI.Builder().auth(auth).baseURL("").build();
        });
  }

  @Test
  public void testCustomHttpClient() {
    OkHttpClient customClient =
        new OkHttpClient.Builder().readTimeout(Duration.ofSeconds(30)).build();

    NewcozeAPI api =
        new NewcozeAPI.Builder().auth(auth).baseURL(BASE_URL).client(customClient).build();

    assertNotNull(api);
  }
}
