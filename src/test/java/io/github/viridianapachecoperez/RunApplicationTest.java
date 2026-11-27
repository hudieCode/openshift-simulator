package io.github.viridianapachecoperez;

import io.github.viridianapachecoperez.model.PlanAction;
import io.github.viridianapachecoperez.pddl.ProblemGenerator;
import io.github.viridianapachecoperez.planner.FastDownwardPlanner;
import io.github.viridianapachecoperez.simulation.SimulationRunner;
import io.github.viridianapachecoperez.simulation.SimulationState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RunApplicationTest {
    @Mock
    ProblemGenerator problemGenerator;
    @Mock
    FastDownwardPlanner planner;
    @Mock
    SimulationRunner simulationRunner;

    @Test
    void runSimulationemptyPlanTest() throws IOException, InterruptedException {
        SimulationState state = mock(SimulationState.class);
        when(problemGenerator.readFile()).thenReturn(state);
        when(planner.executePlanner()).thenReturn(List.of());

        RunApplication.runSimulation(problemGenerator, planner, simulationRunner);
        verify(simulationRunner, never()).run(any(), any());
    }

    @Test
    void runSimulationTest() throws IOException, InterruptedException {
        SimulationState state = mock(SimulationState.class);
        List<PlanAction> plan = List.of(mock(PlanAction.class));

        when(problemGenerator.readFile()).thenReturn(state);
        when(planner.executePlanner()).thenReturn(plan);

        RunApplication.runSimulation(problemGenerator, planner, simulationRunner);

        verify(simulationRunner).run(state, plan);
    }

    @Test
    void runSimulationExceptionTest() throws IOException, InterruptedException {
        SimulationState state = mock(SimulationState.class);
        when(problemGenerator.readFile()).thenReturn(state);
        when(planner.executePlanner()).thenThrow(new RuntimeException("fallo del planner"));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                RunApplication.runSimulation(problemGenerator, planner, simulationRunner)
        );
        assertTrue(ex.getMessage().contains("Error ejecutando la simulación"));
        assertNotNull(ex.getCause());
    }

    @Test
    void runSimulationInterruptedExceptionTest() throws IOException, InterruptedException {
        SimulationState state = mock(SimulationState.class);
        when(problemGenerator.readFile()).thenReturn(state);
        when(planner.executePlanner()).thenThrow(new InterruptedException("fallo del planner"));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                RunApplication.runSimulation(problemGenerator, planner, simulationRunner)
        );
        assertTrue(ex.getMessage().contains("Simulación interrumpida"));
        assertNotNull(ex.getCause());
    }

}