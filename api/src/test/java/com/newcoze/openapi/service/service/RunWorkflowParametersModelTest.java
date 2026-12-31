package com.newcoze.openapi.service.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.newcoze.openapi.client.workflows.run.RunWorkflowReq;
import com.newcoze.openapi.service.utils.Utils;

public class RunWorkflowParametersModelTest {

  @Test
  public void testParametersAcceptsMapAndJsonString() {
    Map<String, Object> map = new HashMap<>();
    map.put("query", "hello");

    RunWorkflowReq reqMap = RunWorkflowReq.builder().workflowID("wf-1").parameters(map).build();
    assertEquals(map, reqMap.getParameters());
    reqMap.setParameters(map);
    assertEquals(map, reqMap.getParameters());
    JsonNode nodeMap = assertDoesNotThrow(() -> Utils.getMapper().readTree(Utils.toJson(reqMap)));
    assertTrue(nodeMap.get("parameters").isObject());
    assertEquals("hello", nodeMap.get("parameters").get("query").asText());

    String jsonStr = "{\"query\":\"hello-string\"}";
    RunWorkflowReq reqStr = RunWorkflowReq.builder().workflowID("wf-1").parameters(jsonStr).build();
    assertEquals(jsonStr, reqStr.getParameters());
    reqStr.setParameters(jsonStr);
    assertEquals(jsonStr, reqStr.getParameters());
    JsonNode nodeStr = assertDoesNotThrow(() -> Utils.getMapper().readTree(Utils.toJson(reqStr)));
    assertTrue(nodeStr.get("parameters").isTextual());
    assertEquals(jsonStr, nodeStr.get("parameters").asText());
  }
}
