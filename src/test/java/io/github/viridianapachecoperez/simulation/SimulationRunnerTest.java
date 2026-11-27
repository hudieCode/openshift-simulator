package io.github.viridianapachecoperez.simulation;

import io.github.viridianapachecoperez.model.PlanAction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimulationRunnerTest {
    @Mock
    SimulationState state;

    SimulationRunner runner = new SimulationRunner();

    @Test
    void run() {
        PlanAction action1 = new PlanAction("schedule_pod", List.of("pod1", "node1"));
        PlanAction action2 = new PlanAction("transition-bound-to-running", List.of("pod1"));
        List<PlanAction> plan = List.of(action1, action2);

        when(state.apply(action1)).thenReturn("resultado 1");
        when(state.apply(action2)).thenReturn("resultado 2");

        runner.run(state, plan);
        InOrder inOrder = inOrder(state);
        inOrder.verify(state).apply(action1);
        inOrder.verify(state).apply(action2);
    }

    @Test
    void runConPlanVacio() {
        List<PlanAction> plan = List.of();

        runner.run(state, plan);

        verify(state, never()).apply(any());
    }
}