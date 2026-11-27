package io.github.viridianapachecoperez.utils;

import io.github.viridianapachecoperez.model.PodAssignedNode;
import io.github.viridianapachecoperez.model.Node;
import io.github.viridianapachecoperez.model.Pod;
import io.github.viridianapachecoperez.model.PodState;
import io.github.viridianapachecoperez.model.PlanAction;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JSONValidatorTest {

    String jsonFileCorrect = """
            {
                "objects": {
                    "node":["node1", "node2"],
                    "pod":["pod1", "pod2", "pod3", "pod4"]
                },
                "init":{
                    "assigned":[
                        ["pod1", "node1"],
                        ["pod2", "node1"],
                        ["pod3", "node2"],
                        ["pod4", "node2"]
                    ],
                    "running":["pod1", "pod3"],
                    "failed": ["pod2"],
                    "bound": ["pod4"],
                    "ready": ["node1"],
                    "notReady": ["node2"]
                },
                "goal":{
                    "ready": ["node1"],
                    "running": ["pod1", "pod2", "pod3", "pod4"]
                }
            }""";

    String jsonFileWithoutInitSeccion = """
            {
                "objects": {
                    "node":["node1","node2","node3", "node4"],
                    "pod":["pod1", "pod2", "pod3", "pod4","pod5", "pod6", "pod7", "pod8"]
                },
                "goal":{
                    "ready": ["node1","node3"],
                    "running": ["pod1", "pod2", "pod3", "pod4","pod5", "pod6", "pod7", "pod8"]
                }
            }""";

    String jsonFileNullInitField = """
            {
                "objects": {
                    "node":["node1","node2","node3", "node4"],
                    "pod":["pod1", "pod2", "pod3", "pod4","pod5", "pod6", "pod7", "pod8"]
                },
                "init":{
                },
                "goal":{
                    "ready": ["node1","node3"],
                    "running": ["pod1", "pod2", "pod3", "pod4","pod5", "pod6", "pod7", "pod8"]
                }
            }""";

    String jsonFileRequiredFieldBound = """
            {
                "objects": {
                    "node":["node1","node2","node3", "node4"],
                    "pod":["pod1", "pod2", "pod3", "pod4","pod5", "pod6", "pod7", "pod8"]
                },
                "init":{
                    "assigned":[
                        ["pod1", "node1"],
                        ["pod2", "node1"],
                        ["pod3", "node2"],
                        ["pod4", "node2"],
                        ["pod5", "node3"],
                        ["pod6", "node3"],
                        ["pod7", "node4"],
                        ["pod8", "node4"]
                    ],
                    "running":["pod1", "pod3","pod5", "pod7"],
                    "failed": ["pod2","pod5"],
                    "ready": ["node1","node3"],
                    "notReady": ["node2","node4"]
                },
                "goal":{
                    "ready": ["node1","node3"],
                    "running": ["pod1", "pod2", "pod3", "pod4","pod5", "pod6", "pod7", "pod8"]
                }
            }""";

    String jsonFileRequiredFieldRunning = """
            {
                "objects": {
                    "node":["node1","node2","node3", "node4"],
                    "pod":["pod1", "pod2", "pod3", "pod4","pod5", "pod6", "pod7", "pod8"]
                },
                "init":{
                    "assigned":[
                        ["pod1", "node1"],
                        ["pod2", "node1"],
                        ["pod3", "node2"],
                        ["pod4", "node2"],
                        ["pod5", "node3"],
                        ["pod6", "node3"],
                        ["pod7", "node4"],
                        ["pod8", "node4"]
                    ],
                    "running":["pod1", "pod3","pod5", "pod7"],
                    "failed": ["pod2","pod5"],
                    "bound": ["pod4","pod8"],
                    "ready": ["node1","node3"],
                    "notReady": ["node2","node4"]
                },
                "goal":{
                    "ready": ["node1","node3"]
                }
            }""";

    ObjectMapper mapper = new ObjectMapper();
    JSONValidator validator = new JSONValidator();

    @Test
    void getDataJSONWithoutInitTest() {
        JsonNode node = mapper.readTree(jsonFileWithoutInitSeccion);
        assertThrows(IllegalArgumentException.class, () -> validator.validateFileStructure(node));
    }

    @Test
    void getDataNullInitTest() {
        JsonNode node = mapper.readTree(jsonFileNullInitField);
        assertThrows(IllegalArgumentException.class, () -> validator.validateFileStructure(node));
    }

    @Test
    void getDataRequiredFieldBoundTest() {
        JsonNode node = mapper.readTree(jsonFileRequiredFieldBound);
        assertThrows(IllegalArgumentException.class, () -> validator.validateFileStructure(node));
    }

    @Test
    void getDataRequiredFieldRunningTest() {
        JsonNode node = mapper.readTree(jsonFileRequiredFieldRunning);
        assertThrows(IllegalArgumentException.class, () -> validator.validateFileStructure(node));
    }

    @Test
    void getJSONNodeDataTest() {
        JsonNode node = mapper.readTree(jsonFileCorrect);
        List<String> listPods = validator.getJSONNodeData(node.get("objects").get("pod"));
        List<String> response = validator.getJSONNodeData(node.get("init").get("bound"));
        validator.validateFileStructure(node);
        validator.validateObjects(node.get("init").get("running"), listPods, "init.running");
        assertEquals(1, response.size());
    }

    @Test
    void getAssignedPodsTest() {
        JsonNode node = mapper.readTree(jsonFileCorrect);
        List<String> listNodes = validator.getJSONNodeData(node.get("objects").get("node"));
        List<String> listPods = validator.getJSONNodeData(node.get("objects").get("pod"));
        List<PodAssignedNode> response = validator.getAssignedPods(node.get("init").get("assigned"), listNodes, listPods);
        assertEquals(4, response.size());
    }

    @Test
    void getAssignedNodesTestThrowPod() {
        JsonNode node = mapper.readTree("""
                {
                    "objects": {
                              "node":["node1", "node2"],
                              "pod":["pod1", "pod2", "pod3", "pod4"]
                          },
                          "init":{
                              "assigned":[
                                  ["pod1", "node1"],
                                  ["pod2", "node1"],
                                  ["pod3", "node3"],
                                  ["pod4", "node2"]
                              ]
                          }
                }
                """);
        List<String> listNodes = validator.getJSONNodeData(node.get("objects").get("node"));
        List<String> listPods = validator.getJSONNodeData(node.get("objects").get("pod"));
        JsonNode assigned = node.get("init").get("assigned");
        assertThrows(IllegalArgumentException.class, () -> validator.getAssignedPods(assigned, listNodes, listPods));
    }

    @Test
    void getAssignedPodsTestThrowPod() {
        JsonNode node = mapper.readTree("""
                {
                    "objects": {
                              "node":["node1", "node2"],
                              "pod":["pod1", "pod2", "pod3", "pod4"]
                          },
                          "init":{
                              "assigned":[
                                  ["pod1", "node1"],
                                  ["pod2", "node1"],
                                  ["pod3", "node2"],
                                  ["pod41", "node2"]
                              ]
                          }
                }
                """);
        List<String> listNodes = validator.getJSONNodeData(node.get("objects").get("node"));
        List<String> listPods = validator.getJSONNodeData(node.get("objects").get("pod"));
        JsonNode assigned = node.get("init").get("assigned");
        assertThrows(IllegalArgumentException.class, () -> validator.getAssignedPods(assigned, listNodes, listPods));
    }

    @Test
    void validateObjectsTest() {
        JsonNode node = mapper.readTree("""
                {
                    "objects": {
                        "node":["node1", "node2"],
                        "pod":["pod1", "pod2", "pod3", "pod4"]
                    },
                    "init":{
                        "assigned":[
                          ["pod1", "node1"],
                          ["pod2", "node1"],
                          ["pod3", "node2"],
                          ["pod41", "node2"]
                      ],
                      "running":["pod1", "pod31"],
                     "failed": ["pod2"],
                     "bound": ["pod4"],
                     "ready": ["node1"],
                     "notReady": ["node2"]
                    }
                }
                """);
        List<String> listPods = validator.getJSONNodeData(node.get("objects").get("pod"));
        assertThrows(IllegalArgumentException.class, () -> validator.validateObjects(node.get("init").get("running"), listPods, "init.running"));
    }

    @Test
    void validateInitialStatesTest(){
        List<String> listPod = List.of("pod1", "pod2", "pod3", "pod4");
        List<String> listRunning = List.of("pod1", "pod3");
        List<String> listFailed = List.of("pod2");
        List<String> listBound = List.of("pod4");
        validator.validateInitialStates(listPod, listRunning, listFailed, listBound);
        assertEquals(2, listRunning.size());
    }

    @Test
    void validateInitialNotStateTest(){
        List<String> listPod = List.of("pod1", "pod2", "pod3", "pod4");
        List<String> listRunning = List.of("pod1", "pod3");
        List<String> listFailed = List.of("pod2");
        List<String> listBound = List.of("pod5");
        assertThrows(IllegalArgumentException.class, () ->  validator.validateInitialStates(listPod, listRunning, listFailed, listBound));
    }

    @Test
    void validateInitialStateThrowsTest(){
        List<String> listPod = List.of("pod1", "pod2", "pod3", "pod4");
        List<String> listRunning = List.of("pod1", "pod3");
        List<String> listFailed = List.of("pod2");
        List<String> listBound = List.of("pod1");
        assertThrows(IllegalArgumentException.class, () ->  validator.validateInitialStates(listPod, listRunning, listFailed, listBound));
    }

    @Test
    void validModelNodeTest() {
        Node node = new Node();
        node.setNode("node1");
        node.setReady(true);
        assertEquals("node1", node.getNodeName());
        assertTrue(node.isReady());
    }

    @Test
    void validModelPodTest(){
        Pod pod = new Pod("Pod1", PodState.RUNNING, "Node1");
        pod.setStartUpReady(true);
        assertEquals(
                "Pod1 [RUNNING, ready, @Node1]",pod.toString());
    }

    @Test
    void validModelPodNullTest(){
        Pod pod2 = new Pod("Pod2", PodState.PENDING, null);
        assertEquals(
                "Pod2 [PENDING, sin nodo]",pod2.toString());
    }

    @Test
    void validModelPodWithoutStateTest(){
        Pod pod2 = new Pod("Pod2", PodState.FAILED, null);
        pod2.setState(null);
        pod2.setStartUpReady(false);
        assertEquals(
                "Pod2 [null, sin nodo]",pod2.toString());
    }

    @Test
    void validPlanActionTest(){
        PlanAction plan = new PlanAction("plan1", List.of());
        assertNotNull(plan.toString());
    }
}