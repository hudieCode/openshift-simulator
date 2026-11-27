package io.github.viridianapachecoperez.simulation;

import io.github.viridianapachecoperez.model.Pod;

import java.util.List;

public interface ActionHandler {
    String handle(Pod pod, List<String> params);
}
