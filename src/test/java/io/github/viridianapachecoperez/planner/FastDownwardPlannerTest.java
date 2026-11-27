package io.github.viridianapachecoperez.planner;

import io.github.viridianapachecoperez.model.PlanAction;
import io.github.viridianapachecoperez.pddl.PlanParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FastDownwardPlannerTest {

    @Mock
    PlanParser planParser;

    FastDownwardPlanner planner;

    @BeforeEach
    void setUp() {
        planner = new FastDownwardPlanner(planParser);
    }

    @Test
    void interpretResultTestTimeOut() throws IOException {
        List<PlanAction> result = planner.interpretResult(false, -1);
        assertTrue(result.isEmpty());
    }

    @Test
    void interpretResultTestError() throws IOException {
        List<PlanAction> result = planner.interpretResult(true, 1);
        assertTrue(result.isEmpty());
    }

    @Test
    void interpretResultTestSuccess() throws IOException {
        List<PlanAction> planEsperado = List.of(mock(PlanAction.class));
        when(planParser.readPlan()).thenReturn(planEsperado);

        List<PlanAction> result = planner.interpretResult(true, 0);

        assertEquals(planEsperado, result);
    }

}