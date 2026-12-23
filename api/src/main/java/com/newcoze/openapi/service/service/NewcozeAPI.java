package com.newcoze.openapi.service.service;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;

import com.newcoze.openapi.api.DatasetAPI;
import com.newcoze.openapi.api.WorkflowAPI;
import com.newcoze.openapi.api.WorkflowChatAPI;
import com.newcoze.openapi.api.WorkflowRunAPI;
import com.newcoze.openapi.api.WorkflowRunHistoryAPI;
import com.newcoze.openapi.service.auth.Auth;
import com.newcoze.openapi.service.service.common.NewcozeLoggerFactory;
import com.newcoze.openapi.service.service.dataset.DatasetService;
import com.newcoze.openapi.service.service.workflow.WorkflowService;
import com.newcoze.openapi.service.utils.UserAgentInterceptor;
import com.newcoze.openapi.service.utils.Utils;
import com.fasterxml.jackson.databind.ObjectMapper;

import okhttp3.ConnectionPool;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

public class NewcozeAPI {
  private static final Logger logger = NewcozeLoggerFactory.getLogger();
  private final String baseURL;
  private final ExecutorService executorService;
  private final Auth auth;
  private final DatasetService datasetAPI;
  private final WorkflowService workflowAPI;

  private NewcozeAPI(
      String baseURL,
      ExecutorService executorService,
      Auth auth,
      DatasetService datasetAPI,
      WorkflowService workflowAPI) {
    this.baseURL = baseURL;
    this.executorService = executorService;
    this.auth = auth;
    this.datasetAPI = datasetAPI;
    this.workflowAPI = workflowAPI;
  }

  public DatasetService datasets() {
    return this.datasetAPI;
  }

  public WorkflowService workflows() {
    return this.workflowAPI;
  }

  public void shutdownExecutor() {
    Objects.requireNonNull(
        this.executorService, "executorService must be set in order to shut down");
    this.executorService.shutdown();
  }

  public static class Builder {
    private String baseURL;
    private Auth auth;
    private OkHttpClient client;
    private int readTimeout = 633000;
    private int connectTimeout = 5000;

    public Builder logger(Logger logger) {
      NewcozeLoggerFactory.setLogger(logger);
      return this;
    }

    public Builder baseURL(String url) {
      this.baseURL = url;
      return this;
    }

    public Builder auth(Auth auth) {
      this.auth = auth;
      return this;
    }

    public Builder client(OkHttpClient client) {
      this.client = client;
      return this;
    }

    public Builder readTimeout(int readTimeout) {
      this.readTimeout = readTimeout;
      return this;
    }

    public Builder connectTimeout(int connectTimeout) {
      this.connectTimeout = connectTimeout;
      return this;
    }

    public NewcozeAPI build() {
      if (this.auth == null) {
        throw new IllegalArgumentException("auth must be set");
      }
      if (this.client == null) {
        this.client =
            defaultClient(
                Duration.ofMillis(this.readTimeout), Duration.ofMillis(this.connectTimeout));
      } else {
        this.client = parseClient(this.client);
      }
      if (this.baseURL == null || this.baseURL.trim().isEmpty()) {
        throw new IllegalArgumentException(
            "baseURL must be set: the SDK does not embed any endpoint, please point it at your own"
                + " Newcoze deployment, e.g. baseURL(\"https://your-newcoze-host\")");
      }
      this.baseURL = this.baseURL.trim();
      if (!this.baseURL.endsWith("/")) {
        // retrofit requires the base url to end with a slash
        this.baseURL = this.baseURL + "/";
      }

      ObjectMapper mapper = Utils.getMapper();
      Retrofit retrofit = defaultRetrofit(client, mapper, this.baseURL);
      ExecutorService executorService = client.dispatcher().executorService();
      DatasetService datasetAPI = new DatasetService(retrofit.create(DatasetAPI.class));
      WorkflowService workflowAPI =
          new WorkflowService(
              retrofit.create(WorkflowAPI.class),
              retrofit.create(WorkflowRunAPI.class),
              retrofit.create(WorkflowRunHistoryAPI.class),
              retrofit.create(WorkflowChatAPI.class));
      return new NewcozeAPI(this.baseURL, executorService, this.auth, datasetAPI, workflowAPI);
    }

    private OkHttpClient parseClient(OkHttpClient client) {
      boolean hasAuthInterceptor = false;
      boolean hasTimeoutInterceptor = false;
      boolean hasUserAgentInterceptor = false;
      for (Interceptor interceptor : client.interceptors()) {
        if (interceptor instanceof AuthenticationInterceptor) {
          hasAuthInterceptor = true;
        }
        if (interceptor instanceof TimeoutInterceptor) {
          hasTimeoutInterceptor = true;
        }
        if (interceptor instanceof UserAgentInterceptor) {
          hasUserAgentInterceptor = true;
        }
      }
      if (hasAuthInterceptor && hasTimeoutInterceptor && hasUserAgentInterceptor) {
        return client;
      }
      OkHttpClient.Builder builder = client.newBuilder();
      if (!hasAuthInterceptor) {
        builder.addInterceptor(new AuthenticationInterceptor(this.auth));
      }
      if (!hasTimeoutInterceptor) {
        builder.addInterceptor(new TimeoutInterceptor());
      }
      if (!hasUserAgentInterceptor) {
        builder.addInterceptor(new UserAgentInterceptor());
      }
      return builder.build();
    }

    private OkHttpClient defaultClient(Duration readTimeout, Duration connectTimeout) {
      return new OkHttpClient.Builder()
          .connectionPool(new ConnectionPool(10, 5, TimeUnit.MINUTES))
          .readTimeout(readTimeout.toMillis(), TimeUnit.MILLISECONDS)
          .connectTimeout(connectTimeout.toMillis(), TimeUnit.MILLISECONDS)
          .addInterceptor(new AuthenticationInterceptor(this.auth))
          .addInterceptor(new TimeoutInterceptor())
          .addInterceptor(new UserAgentInterceptor())
          .build();
    }

    private Retrofit defaultRetrofit(OkHttpClient client, ObjectMapper mapper, String baseURL) {
      return new Retrofit.Builder()
          .baseUrl(baseURL)
          .client(client)
          .addConverterFactory(JacksonConverterFactory.create(mapper))
          .addCallAdapterFactory(APIResponseCallAdapterFactory.create())
          .build();
    }
  }
}
