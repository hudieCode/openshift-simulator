package io.github.viridianapachecoperez;

import io.github.viridianapachecoperez.model.PlanAction;
import io.github.viridianapachecoperez.pddl.ProblemGenerator;
import io.github.viridianapachecoperez.planner.FastDownwardPlanner;
import io.github.viridianapachecoperez.simulation.SimulationRunner;
import io.github.viridianapachecoperez.simulation.SimulationState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.List;

public class RunApplication {

    static Logger logger = LoggerFactory.getLogger(RunApplication.class);

    public static void main(String[] args) throws IOException {
        ProblemGenerator problemGenerator = new ProblemGenerator();
        FastDownwardPlanner planner = new FastDownwardPlanner();
        SimulationRunner simulationRunner = new SimulationRunner();

        runSimulation(problemGenerator, planner, simulationRunner);
    }

    static void runSimulation(ProblemGenerator problemGenerator,
                              FastDownwardPlanner planner,
                              SimulationRunner simulationRunner) throws IOException {
        SimulationState state = problemGenerator.readFile();

        try {
            List<PlanAction> plan = planner.executePlanner();

            if (plan.isEmpty()) {
                logger.info("No se generó un plan. Revisa el log del planner.");
                return;
            }

            simulationRunner.run(state, plan);

        }catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // restaura el flag antes de propagar
            throw new RuntimeException("Simulación interrumpida: " + e.getMessage(), e);
        }catch (Exception e) {
            throw new RuntimeException("Error ejecutando la simulación: " + e.getMessage(), e);

        }
    }
}
