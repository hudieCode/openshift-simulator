package io.github.viridianapachecoperez.simulation;

import io.github.viridianapachecoperez.model.PlanAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

public class SimulationRunner {

    Logger logger = LoggerFactory.getLogger(SimulationRunner.class);

    public void run(SimulationState state, List<PlanAction> plan) {
        logger.info("INICIO de Simulacion");
        logger.debug("Numero de pasos para resolver el problema: {}", plan.size());
        logger.info("A continuacion se muestra la solucion: ");

        int step = 1;
        for (PlanAction action : plan) {
            String description = state.apply(action);
            logger.info("Paso {}: {}", step, description);
            step++;
        }
        logger.info("FIN de Simulacion");
    }
}
