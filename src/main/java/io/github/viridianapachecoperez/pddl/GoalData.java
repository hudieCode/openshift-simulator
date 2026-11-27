package io.github.viridianapachecoperez.pddl;

import java.util.List;

public record GoalData(
        List<String> listGoalReady,
        List<String> listGoalRunning
) {}
