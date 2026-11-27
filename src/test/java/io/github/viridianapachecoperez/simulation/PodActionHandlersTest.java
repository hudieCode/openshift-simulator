package io.github.viridianapachecoperez.simulation;

import io.github.viridianapachecoperez.model.Pod;
import io.github.viridianapachecoperez.model.PodState;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PodActionHandlersTest {
    PodActionHandlers handlers  = new PodActionHandlers();

    @Test
    void schedulePod() {
        Pod pod = new Pod("pod1", PodState.PENDING, null);
        String result = handlers.schedulePod(pod, List.of("schedule_pod", "node1"));
        assertEquals(PodState.BOUND, pod.getState());
        assertEquals("node1", pod.getAssignedNode());
        assertEquals("pod1 programado en node1 (pending -> bound)", result);
    }

    @Test
    void reschedulePod() {
        Pod pod = new Pod("pod1", PodState.PENDING, null);
        String result = handlers.reschedulePod(pod, List.of("pod1","node1", "node2"));
        assertEquals("node2", pod.getAssignedNode());
        assertEquals("pod1 reprogramado de node1 a node2", result);
    }

    @Test
    void deletePod() {
        Pod pod = new Pod("pod1", PodState.FAILED, "node2");
        pod.setStartUpReady(true);
        String result = handlers.deletePod(pod);
        assertEquals(PodState.PENDING, pod.getState());
        assertNull(pod.getAssignedNode());
        assertFalse(pod.isStartUpReady());
        assertEquals("pod1 eliminado por el controller (failed -> pending)", result);
    }

    @Test
    void restartPod() {
        Pod pod = new Pod("pod1", PodState.FAILED, "node2");
        String result = handlers.restartPod(pod);
        assertEquals(PodState.PENDING, pod.getState());
        assertNull(pod.getAssignedNode());
        assertFalse(pod.isStartUpReady());
        assertEquals("pod1 reiniciado por el kubelet (failed -> pending)", result);
    }

    @Test
    void evictPod() {
        Pod pod = new Pod("pod1", PodState.FAILED, "node2");
        String result = handlers.evictPod(pod);
        assertEquals(PodState.PENDING, pod.getState());
        assertNull(pod.getAssignedNode());
        assertFalse(pod.isStartUpReady());
        assertEquals("pod1 desalojado de nodo caído (failed -> pending)", result);
    }

    @Test
    void podReady() {
        Pod pod = new Pod("pod1", PodState.FAILED, null);
        pod.setStartUpReady(false);
        String result = handlers.podReady(pod);
        assertTrue(pod.isStartUpReady());
        assertEquals("pod1 pasó el readiness probe", result);
    }

    @Test
    void transition() {
        Pod pod = new Pod("pod1", PodState.BOUND, null);
        pod.setStartUpReady(true);
        String result = handlers.transition(pod);
        assertEquals(PodState.RUNNING, pod.getState());
        assertTrue(pod.isStartUpReady());
        assertEquals("pod1 en ejecución (bound -> running)", result);
    }
}