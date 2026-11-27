package io.github.viridianapachecoperez.pddl;

import io.github.viridianapachecoperez.model.PodAssignedNode;

import java.util.List;

public record InitData(
        List<PodAssignedNode> listAssigned,
        List<String> listRunning,
        List<String> listFailed,
        List<String> listBound,
        List<String> listReady,
        List<String> listNotReady
) {}
