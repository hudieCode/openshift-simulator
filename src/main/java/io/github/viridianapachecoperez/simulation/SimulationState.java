package io.github.viridianapachecoperez.simulation;

import io.github.viridianapachecoperez.model.Node;
import io.github.viridianapachecoperez.model.PlanAction;
import io.github.viridianapachecoperez.model.Pod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulationState {

    private final Map<String, Pod> pods;
    private final Map<String, Node> nodes;
    private final Map<String, ActionHandler> handlers = new HashMap<>();
    private final PodActionHandlers actions = new PodActionHandlers();

    public SimulationState(Map<String, Pod> pods, Map<String, Node> nodes) {
        this.pods = pods;
        this.nodes = nodes;
        registerHandlers();
    }

    private void registerHandlers() {
        handlers.put("schedule_pod", actions::schedulePod);
        handlers.put("reschedule_pod", actions::reschedulePod);
        handlers.put("delete_pod", (pod, params) -> actions.deletePod(pod));
        handlers.put("restart_pod", (pod, params) -> actions.restartPod(pod));
        handlers.put("evict_pod", (pod, params) -> actions.evictPod(pod));
        handlers.put("pod_ready", (pod, params) -> actions.podReady(pod));
        handlers.put("transition-bound-to-running", (pod, params) -> actions.transition(pod));
    }

    public String apply(PlanAction action) {
        List<String> p = action.getParams();
        if (p.isEmpty()) {
            throw new IllegalArgumentException("Acción sin parámetros: " + action.getName());
        }

        Pod pod = pods.get(p.get(0));
        if (pod == null) {
            throw new IllegalStateException(
                    "La acción '" + action.getName() + "' referencia '" + p.get(0) +
                            "', que no es un pod conocido (¿la acción no tiene un pod como primer parámetro?)");
        }

        ActionHandler handler = handlers.get(action.getName());
        if (handler == null) {
            throw new IllegalArgumentException("Acción desconocida en el plan: " + action.getName());
        }

        return handler.handle(pod, p);
    }
}
