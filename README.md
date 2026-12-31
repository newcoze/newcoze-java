# Newcoze Java SDK

Java SDK aligned 1:1 with the Newcoze OpenAPI v1 specification (`newcoze/docs/openapi.md`).

## Install

```xml
<dependency>
    <groupId>com.newcoze</groupId>
    <artifactId>newcoze-api</artifactId>
    <version>0.4.2</version>
</dependency>
```

## Authentication

Only space-bound API Key authentication (`TokenAuth`) is supported.
The SDK does not embed any endpoint: `baseURL` is required and has to point at your own
Newcoze deployment.

```java
import com.newcoze.openapi.service.auth.TokenAuth;
import com.newcoze.openapi.service.service.NewcozeAPI;

NewcozeAPI client = new NewcozeAPI.Builder()
    .auth(new TokenAuth(System.getenv("NEWCOZE_API_TOKEN")))
    .baseURL(System.getenv("NEWCOZE_API_BASE"))
    .build();
```

`baseURL` must not end with `/` — the SDK appends it, because Retrofit requires it.

## Supported Endpoints (11)

| Endpoint | Method |
|---|---|
| `GET /v1/workflows` | `client.workflows().list(req)` |
| `GET /v1/workflows/:workflow_id` | `client.workflows().retrieve(req)` |
| `POST /v1/workflows/run` | `client.workflows().runs().create(req)` |
| `POST /v1/workflows/stream_run` | `client.workflows().runs().stream(req)` |
| `POST /v1/workflows/resume` | `client.workflows().runs().resume(req)` |
| `POST /v1/workflows/stream_resume` | `client.workflows().runs().streamResume(req)` |
| `GET /v1/workflows/:workflow_id/run_histories/:execute_id` | `client.workflows().runs().histories().retrieve(req)` |
| `POST /v1/workflows/chat` | `client.workflows().chat().stream(req)` |
| `POST /v1/workflows/chat/clear` | `client.workflows().chat().clear(req)` |
| `GET /v1/datasets` | `client.datasets().list(req)` |
| `POST /v1/datasets/retrieval` | `client.datasets().retrieve(req)` |

## Error Handling

Business failures are reported with `code != 0` inside an HTTP 200 response, so the SDK
checks the business code explicitly and raises `NewcozeApiException`:

```java
import com.newcoze.openapi.client.exception.NewcozeApiException;

try {
    client.workflows().retrieve(req);
} catch (NewcozeApiException err) {
    System.out.println(err.getCode() + " " + err.getMsg() + " " + err.getLogID());
}
```

## Streaming

Streaming endpoints return a `Flowable` that has to be subscribed to, and the client
should be shut down when it is no longer needed.

By default `raiseOnError` is **true**: pre-stream HTTP non-2xx responses raise
`NewcozeApiException` (parsed from the JSON `code`/`msg`/`detail.logid` or `X-Log-ID` header,
falling back to HTTP status for non-JSON bodies), and an SSE `Error` event (or chat `error`
event) emitted mid-stream also terminates the stream via `onError` with a
`NewcozeApiException` carrying the business code, clean message, and logid. Pass `false` to
the `raiseOnError` overload to instead emit the Error event as a regular stream item:

```java
Flowable<ChatEvent> flow = client.workflows().chat().stream(req);              // raises onError on SSE error
Flowable<ChatEvent> legacy = client.workflows().chat().stream(req, false);    // emits error item
Flowable<WorkflowEvent> runFlow = client.workflows().runs().stream(runReq, false);
Flowable<WorkflowEvent> resumeFlow = client.workflows().runs().streamResume(resumeReq, false);
flow.subscribe(...);
client.shutdownExecutor();
```

`RunWorkflowReq.parameters` accepts either a `Map<String, Object>` or a JSON string:

```java
RunWorkflowReq req = RunWorkflowReq.builder()
    .workflowID("1001")
    .parameters("{\"query\":\"hi\"}") // or Map.of("query", "hi")
    .build();
```

## Examples

Runnable examples live under [`example/`](./example); they read `NEWCOZE_API_BASE` and
`NEWCOZE_API_TOKEN` from the environment.

## Building

```bash
mvn -B spotless:apply
mvn -B -pl api -am install -Djacoco.skip=true
```
