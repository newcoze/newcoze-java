# Newcoze Java SDK (`com.newcoze:newcoze-api`)

Official Java SDK for the **Newcoze OpenAPI v1** (`/v1/*`): workflows, chatflows, and knowledge datasets.

Built on **Retrofit 2**, **OkHttp 3**, and **Jackson**. Streaming endpoints return **RxJava 2** `io.reactivex.Flowable` instances (SSE). Coordinates: **`com.newcoze:newcoze-api:1.0.0`** · License: **MIT**.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
![Java 8+](https://img.shields.io/badge/bytecode-Java%208%2B-orange.svg)

- Repository: <https://github.com/newcoze/newcoze-java> (default branch `main`, no Git tags)
- Official documentation (planned domain `docs.newcoze.com`, hosted on Cloudflare Pages once deployed — **not live yet**):
  - Quickstart: [English](https://docs.newcoze.com/en/sdk/java/quickstart) | [中文](https://docs.newcoze.com/sdk/java/quickstart)
  - SDK overview: [English](https://docs.newcoze.com/en/sdk/java/) | [中文](https://docs.newcoze.com/sdk/java/)
  - Topics (English — drop `/en` for Chinese): [Workflows](https://docs.newcoze.com/en/sdk/java/workflows) · [Chatflows](https://docs.newcoze.com/en/sdk/java/chatflows) · [Datasets](https://docs.newcoze.com/en/sdk/java/datasets) · [Errors](https://docs.newcoze.com/en/sdk/java/errors)
  - Server deployment: [Installation (English)](https://docs.newcoze.com/en/guide/installation) | [安装部署 (中文)](https://docs.newcoze.com/guide/installation)
  - OpenAPI overview: [English](https://docs.newcoze.com/en/api/) | [中文](https://docs.newcoze.com/api/)

## Environment Requirements

| Item | Requirement & verified behavior |
| --- | --- |
| Runtime Java version | **Java 8 or higher**. `pom.xml` sets `maven.compiler.source` / `maven.compiler.target` to `1.8` (bytecode version 52), so artifacts run on Java 8 and Java 21 (both verified). |
| Build JDK version | **JDK 8–17**: default `mvn install` works directly. **JDK 21**: clean source builds fail with the pinned Lombok `1.18.24` unless overridden with `-Dlombok.version=1.18.34` (see below). |
| Build tool | Maven **3.8.2** (verified). Gradle users consume the result via `mavenLocal()`. |
| Server & API key | A reachable Newcoze deployment (e.g. `http://localhost:8888`) and a workspace API key (`sk-...`) created in `/admin/api-keys`. |

> **Why `-Dlombok.version=1.18.34` is needed on JDK 21**: The repository's root `pom.xml` pins `<lombok.version>1.18.24</lombok.version>`. Lombok 1.18.24 throws `NoSuchFieldError: ... JCTree$JCImport ... qualid` on JDK 21's `javac` internals. Passing `-Dlombok.version=1.18.34` on the Maven command line overrides that property **without modifying `pom.xml`**. On JDK 8–17 omit this flag. Either way the output is still `1.8` bytecode.

> **Windows PowerShell quoting**: PowerShell 5 splits unquoted `-Dspotless.check.skip=true` at the dot and Maven fails with `Unknown lifecycle phase ".check.skip=true"`. Always wrap `"-D..."` arguments in double quotes (works identically in PowerShell, CMD, bash, and zsh).

## Installation (Build from Source — Not on Maven Central)

> **`com.newcoze:newcoze-api:1.0.0` is NOT published to Maven Central.** Depending on it without installing locally first fails to resolve the artifact. (Also note: legacy README snippets showing version `0.4.2` are outdated — current source version is `1.0.0`.)

Clone and install into your local Maven repository (`~/.m2/repository`, or your configured `localRepository`):

```bash
git clone https://github.com/newcoze/newcoze-java.git
cd newcoze-java
```

**Building with JDK 8–17** (`JAVA_HOME` points to JDK 8/11/17):

```bash
mvn -B -pl api -am clean install "-Dspotless.check.skip=true" "-DskipTests" "-Djacoco.skip=true"
```

**Building with JDK 21** (add Lombok override):

```bash
mvn -B -pl api -am clean install "-Dspotless.check.skip=true" "-DskipTests" "-Djacoco.skip=true" "-Dlombok.version=1.18.34"
```

Both commands have been verified to finish with `BUILD SUCCESS`. What the flags do:
- `-pl api -am`: builds only the `api` module (producing `newcoze-api`) and its parent POM, skipping the `example` module.
- `clean`: deletes old `target/classes` so incremental compilation cannot reuse stale classes and mask JDK 21 Lombok failures — do not omit it.
- `"-Dspotless.check.skip=true"`: skips the Spotless format check bound to `validate`.
- `"-DskipTests"` / `"-Djacoco.skip=true"`: skips unit tests and JaCoCo coverage.

On success, parent POM `com.newcoze:newcoze:1.0.0` and artifact `com.newcoze:newcoze-api:1.0.0` are installed locally (with sources and javadoc jars). `api/target/` is gitignored.

### Declare the Dependency in Your Project

**Maven (`pom.xml`)**:

```xml
<properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>

<dependencies>
    <dependency>
        <groupId>com.newcoze</groupId>
        <artifactId>newcoze-api</artifactId>
        <version>1.0.0</version>
    </dependency>
</dependencies>
```

Set `<project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>` (and `<maven.compiler.source>` / `<maven.compiler.target>` to `1.8` or higher) so non-ASCII strings compile cleanly on Windows.

**Gradle — Groovy DSL (`build.gradle`)**:

```groovy
repositories {
    mavenLocal()   // resolves locally installed com.newcoze artifacts
    mavenCentral() // resolves Retrofit, OkHttp, Jackson, RxJava, etc.
}

dependencies {
    implementation 'com.newcoze:newcoze-api:1.0.0'
}
```

**Gradle — Kotlin DSL (`build.gradle.kts`)**:

```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation("com.newcoze:newcoze-api:1.0.0")
}
```

### Transitive Dependencies and Logging

These come in automatically via `newcoze-api` — you normally do **not** declare them yourself:
- `com.squareup.retrofit2:retrofit:2.9.0`, `adapter-rxjava2:2.9.0`, `converter-jackson:2.9.0`
- `io.reactivex.rxjava2:rxjava:2.0.0` (RxJava **2**) and `org.reactivestreams:reactive-streams:1.0.3`
- `com.squareup.okhttp3:okhttp:3.14.9`
- `com.fasterxml.jackson.core:jackson-databind:2.14.2` (you can use `ObjectMapper` directly)
- `org.slf4j:slf4j-api:1.7.30`

**Warnings**:
- Streams return **`io.reactivex.Flowable` (RxJava 2)** — **not** `io.reactivex.rxjava3.core.Flowable` (RxJava 3). Check your imports carefully.
- Only `slf4j-api` is depended on (no binding). Without a binding you get a harmless SLF4J NOP warning; add `slf4j-simple` or `logback-classic` compatible with `slf4j-api` 1.7.x if you want SDK logs.

> **Future Maven Central publication (planned — unavailable today)**: Once published to Maven Central, `mavenLocal()` will no longer be needed and the standard coordinates above will resolve directly from `mavenCentral()`.

## Environment Variables and API Key Scopes

Never hardcode API keys in source code. Examples read `NEWCOZE_API_BASE` and `NEWCOZE_API_TOKEN`:

```bash
export NEWCOZE_API_BASE="http://localhost:8888"   # Root URL — do NOT append /v1; trailing "/" optional
export NEWCOZE_API_TOKEN="sk-your-api-key"
export NEWCOZE_WORKFLOW_ID="your-published-workflow-id"
```

Windows PowerShell:

```powershell
$env:NEWCOZE_API_BASE = "http://localhost:8888"
$env:NEWCOZE_API_TOKEN = "sk-your-api-key"
$env:NEWCOZE_WORKFLOW_ID = "your-published-workflow-id"
```

Scopes (create keys in **Admin Console → API Keys (`/admin/api-keys`)**):
- `workflows:read`: `workflows().list`, `workflows().retrieve`, `runs().histories().retrieve`
- `workflows:run`: `runs().create`, `stream`, `resume`, `streamResume`, `chat().stream`, `chat().clear`
- `datasets:read`: `datasets().list`, `datasets().listVersions` (**does NOT include retrieval**)
- `datasets:retrieve`: `datasets().retrieve` — **independent of `datasets:read`** (a read-only key calling retrieval gets HTTP 403)
- `"*"` (`["*"]`): wildcard for all of the above

> Note: The current Admin Console create-key dialog omits a scope selector, so keys created there default to `["*"]`. For restricted least-privilege keys, create them through the admin API with explicit `scopes`.

Only **published** workflows/chatflows and **enabled, published** datasets are accessible. Production `sk-` keys must **not** use `isDebug(true)` / `executeMode("DEBUG")` (server returns HTTP 403).

## Quickstart (Verified Complete Program)

Save as `src/main/java/com/example/Quickstart.java`:

```java
package com.example;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.workflows.ListWorkflowReq;
import com.newcoze.openapi.client.workflows.WorkflowInfo;
import com.newcoze.openapi.client.workflows.run.RunWorkflowReq;
import com.newcoze.openapi.client.workflows.run.RunWorkflowResp;
import com.newcoze.openapi.service.auth.TokenAuth;
import com.newcoze.openapi.service.service.NewcozeAPI;

public class Quickstart {
  public static void main(String[] args) throws Exception {
    String baseURL = System.getenv("NEWCOZE_API_BASE");
    String apiToken = System.getenv("NEWCOZE_API_TOKEN");
    // Replace with your published workflow ID (string)
    String workflowId = System.getenv().getOrDefault("NEWCOZE_WORKFLOW_ID", "your-published-workflow-id");

    NewcozeAPI client = new NewcozeAPI.Builder()
        .baseURL(baseURL)
        .auth(new TokenAuth(apiToken))
        .build();

    try {
      // 1. List workflows (PageResp<WorkflowInfo>)
      PageResp<WorkflowInfo> page = client.workflows().list(
          ListWorkflowReq.builder().workflowMode("workflow").pageNum(1).pageSize(20).build());
      System.out.println("workflows total=" + page.getTotal() + ", logID=" + page.getLogID());
      for (WorkflowInfo info : page.getItems()) {
        System.out.println(" - " + info.getWorkflowID() + " " + info.getWorkflowName());
      }

      // 2. Run a workflow synchronously (parameters keys must match Start node variables)
      Map<String, Object> params = new HashMap<>();
      params.put("query", "What is the headphone warranty policy?");

      RunWorkflowReq runReq = RunWorkflowReq.builder()
          .workflowID(workflowId)
          .parameters(params)
          .build();

      RunWorkflowResp resp = client.workflows().runs().create(runReq);

      // Note: resp.getData() is a JSON *string* — parse it again with Jackson
      ObjectMapper mapper = new ObjectMapper();
      JsonNode dataNode = mapper.readTree(resp.getData());

      System.out.println("executeID=" + resp.getExecuteID());
      System.out.println("debugUrl=" + resp.getDebugUrl());
      System.out.println("data=" + dataNode);
      System.out.println("logID=" + resp.getLogID());
    } finally {
      // Must shut down the internal OkHttp executor, otherwise the JVM will not exit after main
      client.shutdownExecutor();
    }
  }
}
```

Compile and run from an independent Maven project (with `com.newcoze:newcoze-api:1.0.0` in dependencies):

```bash
mvn -B compile dependency:build-classpath "-Dmdep.outputFile=cp.txt"
```

- macOS / Linux:
  ```bash
  java -cp "target/classes:$(cat cp.txt)" com.example.Quickstart
  ```
- Windows PowerShell (note `;` classpath separator):
  ```powershell
  $cp = "target\classes;" + (Get-Content -Raw cp.txt).Trim()
  java "-Dfile.encoding=UTF-8" -cp $cp com.example.Quickstart
  ```

## Scope and All 12 Endpoints

The SDK covers **only the 12 `/v1/*` OpenAPI endpoints** with workspace API key auth (`Authorization: Bearer sk-...`). It does **not** wrap Studio's internal `/api/*` session-cookie endpoints (workspace/member management, publishing, document upload, MCP/Skills admin, etc.).

Core classes & packages:
- Entry class: **`com.newcoze.openapi.service.service.NewcozeAPI`** (capital `API`, not `NewcozeApi`)
- Auth: `com.newcoze.openapi.service.auth.TokenAuth` (`new TokenAuth(accessToken)`)
- Exception: `com.newcoze.openapi.client.exception.NewcozeApiException`
- Stream type: `io.reactivex.Flowable<T>` (RxJava 2)

| HTTP endpoint | Java SDK call | Return type | Scope |
| --- | --- | --- | --- |
| `GET /v1/workflows` | `client.workflows().list(ListWorkflowReq)` | `PageResp<WorkflowInfo>` | `workflows:read` |
| `GET /v1/workflows/{workflow_id}` | `client.workflows().retrieve(RetrieveWorkflowReq)` | `RetrieveWorkflowResp` | `workflows:read` |
| `POST /v1/workflows/run` | `client.workflows().runs().create(RunWorkflowReq)` | `RunWorkflowResp` | `workflows:run` |
| `POST /v1/workflows/stream_run` | `client.workflows().runs().stream(RunWorkflowReq[, boolean])` | `Flowable<WorkflowEvent>` | `workflows:run` |
| `POST /v1/workflows/resume` | `client.workflows().runs().resume(ResumeRunReq)` | `RunWorkflowResp` | `workflows:run` |
| `POST /v1/workflows/stream_resume` | `client.workflows().runs().streamResume(ResumeRunReq[, boolean])` | `Flowable<WorkflowEvent>` | `workflows:run` |
| `GET /v1/workflows/{workflow_id}/run_histories/{execute_id}` | `client.workflows().runs().histories().retrieve(RetrieveRunHistoryReq)` | `RetrieveRunHistoryResp` | `workflows:read` |
| `POST /v1/workflows/chat` (SSE) | `client.workflows().chat().stream(WorkflowChatReq[, boolean])` | `Flowable<ChatEvent>` | `workflows:run` |
| `POST /v1/workflows/chat/clear` | `client.workflows().chat().clear(ClearChatContextReq)` | `ClearChatContextResp` | `workflows:run` |
| `GET /v1/datasets` | `client.datasets().list(ListDatasetReq)` | `PageResp<Dataset>` | `datasets:read` |
| `POST /v1/datasets/retrieval` | `client.datasets().retrieve(RetrieveDatasetReq)` | `RetrieveDatasetResp` | `datasets:retrieve` |
| `GET /v1/datasets/{dataset_id}/versions` | `client.datasets().listVersions(String, Integer, Integer)` | `ListDatasetVersionsResp` | `datasets:read` |

Important Java SDK conventions:
- **`[boolean]` overloads**: the optional boolean on `stream`, `streamResume`, and `chat().stream` is `raiseOnError` (default `true`), e.g. `stream(req, false)`.
- **Constant classes, not Java `enum`**: `WorkflowEventType`, `WorkflowExecuteStatus`, `WorkflowRunMode`, and `ChatEventType` are classes with `public static final` constants — compare with `WorkflowEventType.MESSAGE.equals(ev.getEvent())` or `.getValue()` (e.g. `getExecuteStatus().getValue()` is `"Success"` / `"Running"` / `"Fail"` / `"Interrupted"`).
- **IDs are `String`**: `workflowID`, `conversationID`, `datasetID`, `executeID` — never parse them to `long`/`int`.
- **`RunWorkflowReq.parameters` is `Object`**: accepts either a `Map<String, Object>` or a raw JSON `String`. (By contrast, `WorkflowChatReq.parameters` is `Map<String, Object>` for extra Start node inputs besides `USER_INPUT`.)
- **Non-stream `getData()` is a `String`**: `RunWorkflowResp.getData()` on `/run` and `/resume` is a JSON string (e.g. `"{\"tag\":\"NC-4\"}"`) — parse with `ObjectMapper.readTree(...)` (and inner fields may themselves be JSON strings depending on the End node). `getExecuteID()`, `getDebugUrl()` (a `String`), `getUsage()`, and `getLogID()` are directly on `RunWorkflowResp`.

## Client Builder and Lifecycle

`NewcozeAPI.Builder` methods:

| Builder method | Default / behavior |
| --- | --- |
| `baseURL(String url)` | **Required** (no default embedded). Both `http://localhost:8888` and `http://localhost:8888/` work — `build()` ensures a trailing `/` for Retrofit. |
| `auth(Auth auth)` | **Required** — pass `new TokenAuth(apiToken)`. Omitting throws `IllegalArgumentException`. |
| `readTimeout(int ms)` | Default `633000` ms (~10.5 minutes, suited to long LLM streams). |
| `connectTimeout(int ms)` | Default `5000` ms. |
| `client(OkHttpClient client)` | Custom OkHttp client; SDK fills in missing auth, timeout, and User-Agent interceptors. |
| `logger(org.slf4j.Logger logger)` | Custom logger for SDK internal logging. |

Per-request timeouts: all request builders extend `BaseReq` and support `.readTimeout(ms)`, `.connectTimeout(ms)`, `.writeTimeout(ms)` (not serialized into JSON).

**Lifecycle — use `client.shutdownExecutor()`, NOT try-with-resources**: `NewcozeAPI` does **not** implement `AutoCloseable` and has **no `close()` method**. Always write:

```java
try {
    // API calls
} finally {
    client.shutdownExecutor(); // graceful shutdown of OkHttp dispatcher executor
}
```

## Streaming Workflows, Async Run, History, and Resume

### Streaming run with `blockingIterable()` (`Flowable`)

```java
import com.newcoze.openapi.client.workflows.run.model.WorkflowEvent;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEventType;
import io.reactivex.Flowable;

Flowable<WorkflowEvent> stream = client.workflows().runs().stream(runReq);

StringBuilder content = new StringBuilder();
for (WorkflowEvent ev : stream.blockingIterable()) {
  if (WorkflowEventType.MESSAGE.equals(ev.getEvent()) && ev.getMessage() != null) {
    content.append(ev.getMessage().getContent());
    System.out.println("node=" + ev.getMessage().getNodeTitle() + " delta=" + ev.getMessage().getContent());
  } else if (WorkflowEventType.DONE.equals(ev.getEvent())) {
    // Java SDK emits Done events (in-stream Error events throw instead under default raiseOnError=true)
    System.out.println("done debugURL=" + (ev.getDebugUrl() != null ? ev.getDebugUrl().getDebugURL() : null));
  }
}
```

You can also subscribe asynchronously with `stream.subscribe(onNext, onError, onComplete)` (`Flowable` is cold — each subscription opens a new HTTP request). Pair `subscribe` with a `CountDownLatch` to wait for termination, and in `onError(Throwable err)` use `err instanceof NewcozeApiException` before casting (network errors arrive as `IOException`/other `Throwable`).

### Async run and run history polling

Set `.isAsync(true)` on `RunWorkflowReq` to get `executeID` immediately (`getData()` is typically null), then poll `histories().retrieve` (path includes `{workflow_id}`):

```java
import java.util.List;
import com.newcoze.openapi.client.workflows.run.RetrieveRunHistoryReq;
import com.newcoze.openapi.client.workflows.run.RetrieveRunHistoryResp;
import com.newcoze.openapi.client.workflows.run.model.WorkflowRunHistory;

RunWorkflowResp asyncResp = client.workflows().runs().create(
    RunWorkflowReq.builder().workflowID(workflowId).parameters(params).isAsync(true).build());

String executeID = asyncResp.getExecuteID();
RetrieveRunHistoryResp hist = client.workflows().runs().histories().retrieve(
    RetrieveRunHistoryReq.builder().workflowID(workflowId).executeID(executeID).build());

List<WorkflowRunHistory> histories = hist.getHistories(); // List<WorkflowRunHistory>, NOT a single object
if (histories != null && !histories.isEmpty()) {
  WorkflowRunHistory item = histories.get(0);
  String status = item.getExecuteStatus().getValue(); // "Success", "Running", "Fail", "Interrupted"
  System.out.println("status=" + status + " output=" + item.getOutput()); // input/output are JSON strings
}
```

(Static factory `RetrieveRunHistoryReq.of(workflowID, executeID)` also exists — note parameter order `workflowID` then `executeID`. Using the builder is less error-prone.)

### Interrupt and resume (`runs().resume` / `runs().streamResume`)

Interrupt info is at `RunWorkflowResp.getInterruptData()` on sync responses, but at `ev.getInterrupt().getInterruptData()` inside streaming events. `ResumeRunReq` fields (`workflowID`, `eventID`, `interruptType` (`Integer`), `resumeData` (`String`)) are all required (`@NonNull`):

```java
import com.newcoze.openapi.client.workflows.run.ResumeRunReq;
import com.newcoze.openapi.client.workflows.run.model.WorkflowEventInterruptData;

WorkflowEventInterruptData intData = intResp.getInterruptData(); // non-null when interrupted
if (intData != null) {
  ResumeRunReq resumeReq = ResumeRunReq.builder()
      .workflowID(workflowId)
      .eventID(intData.getEventID())
      .interruptType(intData.getType())
      .resumeData("{\"reason\":\"device not charging\"}") // JSON object string for input nodes
      .build();

  RunWorkflowResp resumed = client.workflows().runs().resume(resumeReq);
  System.out.println("resumed data=" + resumed.getData());
}
```

- Input nodes (`interruptType = 5`): `resumeData` must be a JSON object string (e.g. `"{\"reason\":\"...\"}"`, or `"{}"` when no fields are required) — empty/invalid JSON returns HTTP 400. Keys must match `intData.getRequiredParameters()`.
- Question nodes (`interruptType = 2`): pass the user's answer text directly in `resumeData`.
- Streaming resume: `client.workflows().runs().streamResume(resumeReq)` or `streamResume(resumeReq, false)` returning `Flowable<WorkflowEvent>`.

## Chatflows (Streaming Only)

`WorkflowChatService` (`client.workflows().chat()`) exposes **only `stream(...)` and `clear(...)`** — no non-stream chat method. Aggregate `conversation.message.delta` (or read `conversation.message.completed`) for a complete answer. Requires scope `workflows:run` and a **chatflow ID** (passing a regular workflow ID throws `NewcozeApiException` with `getCode() == 400`).

```java
import com.newcoze.openapi.client.common.ChatEvent;
import com.newcoze.openapi.client.common.ChatEventType;
import com.newcoze.openapi.client.workflows.chat.ChatInputMessage;
import com.newcoze.openapi.client.workflows.chat.ClearChatContextReq;
import com.newcoze.openapi.client.workflows.chat.ClearChatContextResp;
import com.newcoze.openapi.client.workflows.chat.WorkflowChatReq;

WorkflowChatReq req = WorkflowChatReq.builder()
    .workflowID("your-published-chatflow-id")
    .message(ChatInputMessage.buildText("Hello, my name is Lin.")) // or .builder().content("...").build()
    // .conversationID(existingConversationId) // omit on turn 1; pass to continue context on turn 2+
    .build();

String conversationId = null;
StringBuilder answer = new StringBuilder();

for (ChatEvent ev : client.workflows().chat().stream(req).blockingIterable()) {
  if (ev.getChat() != null && ev.getChat().getConversationID() != null) {
    conversationId = ev.getChat().getConversationID();
  }
  if (ev.getMessage() != null
      && ChatEventType.CONVERSATION_MESSAGE_DELTA.equals(ev.getEvent())
      && "answer".equals(ev.getMessage().getType())) {
    answer.append(ev.getMessage().getContent());
  }
  // Note: under raiseOnError=false, error events are emitted as items; handle errors before checking isDone()
  if (ev.isDone()) {
    break;
  }
}

// Clear context: keeps conversation_id, creates a new section_id (returned as getId())
ClearChatContextResp clearResp = client.workflows().chat().clear(
    ClearChatContextReq.builder()
        .conversationID(conversationId)
        .workflowID("your-published-chatflow-id") // optional
        .build());
System.out.println("new section_id=" + clearResp.getId() + ", conversationID=" + clearResp.getConversationID());
```

Multi-turn memory requires conversation history enabled on the LLM node in the canvas. `message.getContent()` may be a JSON string if your chatflow End node outputs structured variables.

## Knowledge Datasets

Scope reminder: list & versions need `datasets:read`; retrieval needs **`datasets:retrieve`**:

```java
import java.util.List;
import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.dataset.ListDatasetReq;
import com.newcoze.openapi.client.dataset.ListDatasetVersionsResp;
import com.newcoze.openapi.client.dataset.RetrieveDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetResp;
import com.newcoze.openapi.client.dataset.model.Dataset;
import com.newcoze.openapi.client.dataset.model.DatasetVersion;
import com.newcoze.openapi.client.dataset.model.RetrievalSetting;
import com.newcoze.openapi.client.dataset.model.RetrievedRecord;

// 1. List datasets (datasets:read) — returns PageResp<Dataset> with getItems()
PageResp<Dataset> dsPage = client.datasets().list(
    ListDatasetReq.builder().pageNum(1).pageSize(20).build());
for (Dataset d : dsPage.getItems()) {
  System.out.println(d.getDatasetID() + " | " + d.getName() + " | " + d.getLatestVersion());
}

// 2. List published versions (datasets:read) — positional args: (String datasetID, Integer pageNum, Integer pageSize)
ListDatasetVersionsResp verResp = client.datasets().listVersions("your-numeric-dataset-id", 1, 20);
for (DatasetVersion v : verResp.getVersions()) {
  System.out.println(v.getVersion() + " | releaseID=" + v.getReleaseID() + " | publishedAt(ms)=" + v.getPublishedAt());
}

// 3. Retrieve (datasets:retrieve — NOT datasets:read!)
RetrieveDatasetReq retReq = RetrieveDatasetReq.builder()
    .knowledgeID("your-numeric-dataset-id") // required; dataset_id from list goes here
    .query("headphone warranty")
    .version("latest")                     // optional: "latest" (default) | "v1.0.0" | "external" — NOT "draft"
    .retrievalSetting(RetrievalSetting.builder()
        .topK(3)                           // top_k 1..50 — must be nested in retrievalSetting!
        .scoreThreshold(0.0)               // score_threshold 0..1 — type is Double, write 0.0 (not int 0!)
        .build())
    .searchType("hybrid")                  // "hybrid" | "semantic" | "full_text"
    .enableRerank(false)
    .build();

RetrieveDatasetResp ret = client.datasets().retrieve(retReq);
for (RetrievedRecord r : ret.getRecords()) {
  System.out.println("score=" + r.getScore() + " title=" + r.getTitle() + " content=" + r.getContent());
}
System.out.println("version=" + ret.getVersion() + " releaseID=" + ret.getReleaseID() + " logID=" + ret.getLogID());
```

Retrieval pitfalls (verified):
- **No top-level `topK` / `scoreThreshold` fields**: they exist only on `retrievalSetting` (`RetrievalSetting`). `scoreThreshold` is `Double` (`0.0`), `topK` is `Integer`.
- **Flat success response — `getCode()` is `null`**: `retrieve` maps a Dify-compatible flat body (`records`, `knowledge_id`, `version`, `release_id`, `manifest_hash`), so `ret.getCode()` is **`null` on success**. Never write `if (ret.getCode() == 0)` — normal return from `retrieve(...)` already means success. Trace ID comes from `ret.getLogID()` (`X-Log-ID` header).
- **`score_threshold` rules**: Non-zero `score_threshold` is only allowed for semantic search or when `enable_rerank` is true (server enforces this). Hybrid RRF scores are typically ~`0.03`, so avoid high thresholds with `hybrid`.
- **Local validation before HTTP**: blank `knowledgeID`/`query` or `version("draft")` throws `IllegalArgumentException` from `DatasetService`; omitting/passing `null` to `@NonNull` fields (like `knowledgeID`) throws Lombok's `NullPointerException`. Non-numeric `datasetID` in `listVersions` throws `IllegalArgumentException("datasetID must be a numeric string")`.
- Error payload for retrieval may carry both `code` and Dify-style `error_code`/`error_msg` — the SDK picks non-zero `code`, then `error_code`, then HTTP status into `getCode()`, and populates `getMsg()` from `msg`/`error_msg`/etc.

## Error Handling (`NewcozeApiException`) and `raiseOnError`

`NewcozeApiException` (`com.newcoze.openapi.client.exception.NewcozeApiException`) extends **`RuntimeException`** (unchecked — no `throws` on method signatures). Public getters verified via `javap` and live calls:

- `getCode()` (`int`): business code (e.g. `305000002`, `105000xxx`) or HTTP status (`400`, `401`, `403`, `404`, `429`, `500`). Priority: non-zero `code` -> non-zero `error_code` -> HTTP status.
- `getMsg()` (`String`): server message (`msg` -> `error_msg` -> `error_message` -> `message`).
- `getLogID()` (`String`): trace ID (note capitalization **`LogID`** — not `LogId` or `logid`); from `X-Log-ID` header or `detail.logid`.
- `getMessage()` (`String`): formatted as `"code=<code>, message=<msg>, logid=<logID>"` — branch on `getCode()`, not on `getMessage()` text.

Error categories:

| Category | Examples | Java type |
| --- | --- | --- |
| Local parameter validation | Missing `baseURL`/`auth`, blank `knowledgeID`, `version("draft")`, non-digit `datasetID` | `IllegalArgumentException` (not `NewcozeApiException`) |
| Lombok `@NonNull` | Omitting/`null` required builder fields (`workflowID`, `message`, etc.) | `NullPointerException` |
| API / business / in-stream failure | HTTP 400/401/403/404/429/5xx; **HTTP 200 with `code != 0`** (`305000002`); SSE `Error`/`error` (default) | `NewcozeApiException` |
| Network / IO / decode errors | Connection refused, `SocketTimeoutException`, bad body | Non-stream: wrapped in `RuntimeException` (see `getCause()`); Stream: delivered to `onError` (`IOException` etc.) |

### Stream `raiseOnError` overload behavior

Applies to `runs().stream(req, boolean)`, `runs().streamResume(req, boolean)`, and `chat().stream(req, boolean)` (default when omitted: `true`):

| Stage | Default (`raiseOnError = true`) | `stream(req, false)` (`raiseOnError = false`) |
| --- | --- | --- |
| **Pre-stream failure** (401 key, 403 scope, 400 unpublished/wrong type, HTTP 200 JSON error envelope before SSE) | `onError` emits `NewcozeApiException` (`blockingIterable()` rethrows it directly unwrapped) | **STILL emits `NewcozeApiException` via `onError`!** `raiseOnError=false` never suppresses pre-stream errors. |
| **In-stream SSE error event** (`Error` on workflow streams, `error` on chat) | `onError` emits `NewcozeApiException` (`getCode()` e.g. `305000002`, `getLogID()` set). With `blockingIterable()`, RxJava throws the original `NewcozeApiException` instance. | Emitted as a **normal item** on the `Flowable` — no exception thrown |

When `raiseOnError = false`, field names on the emitted error item differ from `NewcozeApiException`:

```java
for (WorkflowEvent ev : client.workflows().runs().stream(runReq, false).blockingIterable()) {
  if (WorkflowEventType.ERROR.equals(ev.getEvent()) && ev.getError() != null) {
    // WorkflowEventError fields: getErrorCode() (int), getErrorMessage(), getDebugUrl(), getLogid()
    // (different names from NewcozeApiException's getCode()/getMsg()!)
    System.err.println("stream Error item: code=" + ev.getError().getErrorCode()
        + " msg=" + ev.getError().getErrorMessage() + " logid=" + ev.getError().getLogid());
  } else if (WorkflowEventType.MESSAGE.equals(ev.getEvent()) && ev.getMessage() != null) {
    System.out.print(ev.getMessage().getContent());
  }
}
```

- For chat `chat().stream(req, false)`, error items have `ev.getEvent() == ChatEventType.ERROR` and `ev.getError()` is `ChatError` with **`getCode()` / `getMsg()` / `getDebugUrl()` / `getLogid()`**.
- `ChatEvent.isDone()` returns `true` for both `done` and `error` events — check `ev.getEvent() == ChatEventType.ERROR` before `if (ev.isDone()) break;` when `raiseOnError = false`.

### Retry guidance

- Safer to retry (with exponential backoff and limits): read-only idempotent calls (`list`, `retrieve`, `listVersions`, `histories().retrieve`), HTTP 429, HTTP 5xx.
- Retry with caution: sync `runs().create` (timeout may mean server already ran it — poll `histories().retrieve` if you have `executeID`), `resume`/`streamResume` (re-resuming a consumed event returns HTTP 400), external side effects.
- Do not retry: 401 (fix key), 403 (fix scope or remove debug flags), 400 malformed params.
- Never log raw `sk-...` tokens or `Authorization` headers.

## License

MIT — see [`LICENSE`](./LICENSE).
