package com.newcoze.openapi.service.service.common;

import com.newcoze.openapi.client.common.ChatEvent;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import okhttp3.ResponseBody;
import retrofit2.Call;

public class ChatStream {
  /**
   * Streams chat events with `raiseOnError=true` by default: SSE `error` events are delivered via
   * `onError` as `NewcozeApiException`. Use {@link #stream(Call, boolean)} with `false` to receive
   * error events as items.
   */
  public static Flowable<ChatEvent> stream(Call<ResponseBody> apiCall) {
    return stream(apiCall, true);
  }

  public static Flowable<ChatEvent> stream(Call<ResponseBody> apiCall, boolean raiseOnError) {
    return Flowable.create(
        emitter -> apiCall.enqueue(new ChatEventCallback(emitter, raiseOnError)),
        BackpressureStrategy.BUFFER);
  }
}
