package io.github.viridianapachecoperez.pddl;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import io.github.viridianapachecoperez.model.Node;
import io.github.viridianapachecoperez.model.Pod;
import io.github.viridianapachecoperez.model.PodAssignedNode;
import io.github.viridianapachecoperez.model.PodState;
import io.github.viridianapachecoperez.simulation.SimulationState;
import io.github.viridianapachecoperez.utils.JSONValidator;
import io.github.viridianapachecoperez.utils.PDDLWriter;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ProblemGenerator {

    JSONValidator validator;
    PDDLWriter pddlWriter;
    ObjectMapper mapper;
    ObjectData objectData;
    InitData initData;
    GoalData goalData;

    public ProblemGenerator() {
        this.validator = new JSONValidator();
        this.pddlWriter = new PDDLWriter();
        this.mapper = JsonMapper.builder().build();
    }

    Logger logger = Logger.getLogger(ProblemGenerator.class.getName());
    private static final String READY = "ready";
    private static final String RUNNING = "running";

    public ProblemGenerator(JSONValidator validator, PDDLWriter pddlWriter, ObjectMapper  mapper) {
        this.validator = validator;
        this.pddlWriter = pddlWriter;
        this.mapper = mapper;
    }

    public SimulationState readFile() throws IOException {
        Path filePath = Paths.get("json","problem.json");

        try{
            JsonNode node = mapper.readTree(new File(filePath.toUri()));
            return getData(node);

        } catch(JacksonException e){
            throw new IOException("Error al leer el archivo: " + e.getMessage(), e);
        }
    }

    public SimulationState getData(JsonNode node){
        validator.validateFileStructure(node);

        JsonNode objects = node.get("objects");
        List<String> listNodes = validator.getJSONNodeData(objects.get("node"));
        List<String> listPods = validator.getJSONNodeData(objects.get("pod"));

        JsonNode init = node.get("init");
        List<PodAssignedNode> listAssigned = validator.getAssignedPods(init.get("assigned"), listNodes, listPods);

        validator.validateObjects(init.get(RUNNING), listPods, "init.running");
        List<String> listRunning = validator.getJSONNodeData(init.get(RUNNING));

        validator.validateObjects(init.get("failed"), listPods, "init.failed");
        List<String> listFailed = validator.getJSONNodeData(init.get("failed"));

        validator.validateObjects(init.get("bound"), listPods, "init.bound");
        List<String> listBound = validator.getJSONNodeData(init.get("bound"));

        validator.validateInitialStates(listRunning, listFailed, listBound, listPods);

        validator.validateObjects(init.get(READY), listNodes, "init.ready");
        List<String> listReady = validator.getJSONNodeData(init.get(READY));

        validator.validateObjects(init.get("notReady"), listNodes, "init.notReady");
        List<String> listNotReady = validator.getJSONNodeData(init.get("notReady"));

        JsonNode goal = node.get("goal");
        validator.validateObjects(goal.get(READY), listNodes, "goal.ready");
        List<String> listGoalReady = validator.getJSONNodeData(goal.get(READY));

        validator.validateObjects(goal.get(RUNNING), listPods, "goal.running");
        List<String> listGoalRunning = validator.getJSONNodeData(goal.get(RUNNING));

        objectData = new ObjectData(listPods,listNodes);
        initData = new InitData(listAssigned, listRunning, listFailed, listBound, listReady, listNotReady);
        goalData = new GoalData(listGoalReady, listGoalRunning);

        generateProblemFile(objectData, initData, goalData);

        return buildInitialState(objectData, initData);
    }

    public void generateProblemFile(ObjectData objectData, InitData initData, GoalData goalData) {
        String path = System.getProperty("user.dir");
        String pathFileOut = path + File.separator + "pddl" + File.separator;

        try(PrintWriter writer = new PrintWriter(new File(pathFileOut + "problem.pddl"))){
            writer.println("(define (problem openshift-simulator)");
            writer.println("    (:domain openshift-simulator)");
            writer.println();

            writer.println("    (:objects");
            pddlWriter.writeObjects(writer, objectData.listNodes());
            writer.println("- node");
            pddlWriter.writeObjects(writer, objectData.listPods());
            writer.println("- pod");
            writer.println("    )");
            writer.println();

            writer.println("    (:init");
            pddlWriter.writeInit(writer, initData);
            writer.println("    )");
            writer.println();

            writer.println("    (:goal (and");
            pddlWriter.getState(writer, goalData.listGoalReady(), "ready-state");
            pddlWriter.getState(writer, goalData.listGoalRunning(), "running-state");
            writer.println("    ))");
            writer.println(")");

        }catch(IOException e){
            throw new RuntimeException("Error al generar el archivo PDDL: " + e.getMessage(), e);

        }
    }

    private SimulationState buildInitialState(ObjectData object, InitData init) {

        Map<String, String> assignedMap = new HashMap<>();
        for (PodAssignedNode a : init.listAssigned()) {
            assignedMap.put(a.getPod(), a.getNode());
        }

        Map<String, Pod> pods = new HashMap<>();
        for (String podId : object.listPods()) {
            PodState state = PodState.PENDING; // default si no aparece en ninguna lista
            if (init.listRunning().contains(podId)) state = PodState.RUNNING;
            else if (init.listFailed().contains(podId)) state = PodState.FAILED;
            else if (init.listBound().contains(podId)) state = PodState.BOUND;

            Pod pod = new Pod(podId, state, assignedMap.get(podId));
            if (state == PodState.RUNNING) {
                pod.setStartUpReady(true); // ya pasó el readiness probe, si no ni estaría running
            }
            pods.put(podId, pod);
        }

        Map<String, Node> nodes = new HashMap<>();
        for (String nodeId : object.listNodes()) {
            Node node = new Node();
            node.setNode(nodeId);
            node.setReady(init.listReady().contains(nodeId));
            nodes.put(nodeId, node);
        }

        return new SimulationState(pods, nodes);
    }
}
