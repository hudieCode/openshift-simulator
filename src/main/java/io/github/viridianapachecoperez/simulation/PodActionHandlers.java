package io.github.viridianapachecoperez.simulation;

import io.github.viridianapachecoperez.model.Pod;
import io.github.viridianapachecoperez.model.PodState;

import java.util.List;

public class PodActionHandlers {

    public String schedulePod(Pod pod, List<String> p) {
        pod.setState(PodState.BOUND);
        pod.setAssignedNode(p.get(1));
        return String.format("%s programado en %s (pending -> bound)", pod.getPodName(), p.get(1));
    }

    public String reschedulePod(Pod pod, List<String> p) {
        String from = p.get(1);
        String to = p.get(2);
        pod.setAssignedNode(to);
        return String.format("%s reprogramado de %s a %s", pod.getPodName(), from, to);
    }

    public String deletePod(Pod pod) {
        pod.setState(PodState.PENDING);
        pod.setAssignedNode(null);
        pod.setStartUpReady(false);
        return String.format("%s eliminado por el controller (failed -> pending)", pod.getPodName());
    }

    public String restartPod(Pod pod) {
        pod.setState(PodState.PENDING);
        pod.setAssignedNode(null);
        pod.setStartUpReady(false);
        return String.format("%s reiniciado por el kubelet (failed -> pending)", pod.getPodName());
    }

    public String evictPod(Pod pod) {
        pod.setState(PodState.PENDING);
        pod.setAssignedNode(null);
        pod.setStartUpReady(false);
        return String.format("%s desalojado de nodo caído (failed -> pending)", pod.getPodName());
    }

    public String podReady(Pod pod) {
        pod.setStartUpReady(true);
        return String.format("%s pasó el readiness probe", pod.getPodName());
    }

    public String transition(Pod pod) {
        pod.setState(PodState.RUNNING);
        return String.format("%s en ejecución (bound -> running)", pod.getPodName());
    }
}
