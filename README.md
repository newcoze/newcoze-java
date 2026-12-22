# Newcoze Java SDK

Java SDK aligned 1:1 with the Newcoze OpenAPI v1 specification (`docs/openapi.md`).

## Authentication

Only space-bound API Key authentication (`TokenAuth`) is supported:

```java
CozeAPI coze = new CozeAPI.Builder()
    .auth(new TokenAuth(System.getenv("NEWCOZE_API_TOKEN")))
    .baseURL("http://localhost:8888")
    .build();
```

## Supported Endpoints (11)

| Endpoint | Method |
|---|---|
| `GET /v1/workflows` | `coze.workflows().list(req)` |
| `GET /v1/workflows/:workflow_id` | `coze.workflows().retrieve(req)` |
| `POST /v1/workflows/run` | `coze.workflows().runs().create(req)` |
| `POST /v1/workflows/stream_run` | `coze.workflows().runs().stream(req)` |
| `POST /v1/workflows/resume` | `coze.workflows().runs().resume(req)` |
| `POST /v1/workflows/stream_resume` | `coze.workflows().runs().streamResume(req)` |
| `GET /v1/workflows/:workflow_id/run_histories/:execute_id` | `coze.workflows().runs().histories().retrieve(req)` |
| `POST /v1/workflows/chat` | `coze.workflows().chat().stream(req)` |
| `POST /v1/workflows/chat/clear` | `coze.workflows().chat().clear(req)` |
| `GET /v1/datasets` | `coze.datasets().list(req)` |
| `POST /v1/datasets/retrieve` | `coze.datasets().retrieve(req)` |
