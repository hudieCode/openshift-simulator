package io.github.viridianapachecoperez.simulation;

import io.github.viridianapachecoperez.model.Node;
import io.github.viridianapachecoperez.model.PlanAction;
import io.github.viridianapachecoperez.model.Pod;
import io.github.viridianapachecoperez.model.PodState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SimulationStateTest {

    @Test
    void applyExceptionTest() {
        Map<String, Pod> pods = new HashMap<>();
        Map<String, Node> nodes = new HashMap<>();
        SimulationState state = new SimulationState(pods, nodes);

        PlanAction action = new PlanAction("schedule_pod", List.of());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> state.apply(action));
        assertTrue(ex.getMessage().contains("schedule_pod"));
    }

    @Test
    void applyPodInexistenteTest() {
        Map<String, Pod> pods = new HashMap<>();
        Map<String, Node> nodes = new HashMap<>();
        SimulationState state = new SimulationState(pods, nodes);
        PlanAction action = new PlanAction("schedule_pod", List.of("", "node1", "node2"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.apply(action));
        assertTrue(ex.getMessage().contains("schedule_pod"));
        assertNotNull(nodes);
    }

    @Test
    void applyPodExistenteTest() {
        Map<String, Pod> pods = new HashMap<>();
        pods.put("pod1", new Pod("pod1", PodState.PENDING, null));
        Map<String, Node> nodes = new HashMap<>();
        SimulationState state = new SimulationState(pods, nodes);

        PlanAction action = new PlanAction("schedule_pod", List.of("pod1", "node1"));

        String result = state.apply(action);
        assertEquals(PodState.BOUND,pods.get("pod1").getState());
        assertEquals("pod1 programado en node1 (pending -> bound)", result);
    }

    @Test
    void applyAccionDesconocidaTest() {
        Map<String, Pod> pods = new HashMap<>();
        pods.put("pod1", new Pod("pod1", PodState.PENDING, null));
        Map<String, Node> nodes = new HashMap<>();
        SimulationState state = new SimulationState(pods, nodes);

        PlanAction action = new PlanAction("update_pod", List.of("pod1", "node1"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> state.apply(action));
        assertTrue(ex.getMessage().contains("update_pod"));

    }
}