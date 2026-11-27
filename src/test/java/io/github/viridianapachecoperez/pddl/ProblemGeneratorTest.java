package io.github.viridianapachecoperez.pddl;

import tools.jackson.core.exc.JacksonIOException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import io.github.viridianapachecoperez.model.PodAssignedNode;
import io.github.viridianapachecoperez.simulation.SimulationState;
import io.github.viridianapachecoperez.utils.JSONValidator;
import io.github.viridianapachecoperez.utils.PDDLWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProblemGeneratorTest {

    ProblemGenerator problemGenerator;
    @Mock
    JSONValidator validator;
    @Mock
    PDDLWriter pddlWriter;
    @Mock
    ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        problemGenerator = new ProblemGenerator(validator, pddlWriter, mapper);
    }

    String jsonFile = """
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

    @Test
    void constructorTest() {
        ProblemGenerator pg = new ProblemGenerator();
        assertNotNull(pg);
    }

    @Test
    void readFileExceptionTest() {
        when(mapper.readTree(any(File.class)))
                .thenThrow(JacksonIOException.construct(new IOException("error simulado")));

        IOException ex = assertThrows(IOException.class, () -> problemGenerator.readFile());

        assertNotNull(ex.getCause());
    }

    @Test
    void getDataExceptionTest() throws IOException {

        Path pddlDir = Paths.get(System.getProperty("user.dir"), "pddl");
        Path pddlDirBackup = Paths.get(System.getProperty("user.dir"), "pddl_backup");

        boolean existiaOriginalmente = Files.exists(pddlDir);
        if (existiaOriginalmente) {
            Files.move(pddlDir, pddlDirBackup);
        }

        try {
            ObjectData objectData = new ObjectData(List.of("pod1"), List.of("node1"));
            InitData initData = new InitData(List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
            GoalData goalData = new GoalData(List.of(), List.of());

            // When / Then
            RuntimeException ex = assertThrows(RuntimeException.class, () ->
                    problemGenerator.generateProblemFile(objectData, initData, goalData)
            );
            assertNotNull(ex.getCause());
            assertInstanceOf(IOException.class, ex.getCause());

        } finally {
            if (existiaOriginalmente) {
                Files.deleteIfExists(pddlDir);
                Files.move(pddlDirBackup, pddlDir);
            }
        }
    }

    @Test
    void getDataTest() throws IOException {
        // Given
        ObjectMapper realMapper = new ObjectMapper();
        JsonNode node = realMapper.readTree(jsonFile);
        JsonNode objects = node.get("objects");
        JsonNode init = node.get("init");
        JsonNode goal = node.get("goal");

        List<String> listNodes = List.of("node1", "node2");
        List<String> listPods = List.of("pod1", "pod2", "pod3", "pod4");
        List<PodAssignedNode> listAssigned = List.of(
                new PodAssignedNode("pod1", "node1"),
                new PodAssignedNode("pod2", "node1"),
                new PodAssignedNode("pod3", "node2"),
                new PodAssignedNode("pod4", "node2")
        );
        List<String> listRunning = List.of("pod1", "pod3");
        List<String> listFailed = List.of("pod2");
        List<String> listBound = List.of("pod4");
        List<String> listReady = List.of("node1");
        List<String> listNotReady = List.of("node2");
        List<String> listGoalReady = List.of("node1");
        List<String> listGoalRunning = List.of("pod1", "pod2", "pod3", "pod4");

        // When
        when(mapper.readTree(any(File.class))).thenReturn(node);
        when(validator.getJSONNodeData(objects.get("node"))).thenReturn(listNodes);
        when(validator.getJSONNodeData(objects.get("pod"))).thenReturn(listPods);
        when(validator.getAssignedPods(init.get("assigned"), listNodes, listPods)).thenReturn(listAssigned);
        when(validator.getJSONNodeData(init.get("running"))).thenReturn(listRunning);
        when(validator.getJSONNodeData(init.get("failed"))).thenReturn(listFailed);
        when(validator.getJSONNodeData(init.get("bound"))).thenReturn(listBound);
        when(validator.getJSONNodeData(init.get("ready"))).thenReturn(listReady);
        when(validator.getJSONNodeData(init.get("notReady"))).thenReturn(listNotReady);
        when(validator.getJSONNodeData(goal.get("ready"))).thenReturn(listGoalReady);
        when(validator.getJSONNodeData(goal.get("running"))).thenReturn(listGoalRunning);

        SimulationState response = problemGenerator.readFile();

        // Then
        assertNotNull(response);
    }
}