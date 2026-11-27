package io.github.viridianapachecoperez.planner;

import io.github.viridianapachecoperez.model.PlanAction;
import io.github.viridianapachecoperez.pddl.PlanParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class FastDownwardPlanner {

      PlanParser planParser;
      Logger logger = LoggerFactory.getLogger(FastDownwardPlanner.class);

      public FastDownwardPlanner() {
            this.planParser = new PlanParser();
      }

      public FastDownwardPlanner(PlanParser planParser) {
            this.planParser = planParser;
      }

      public List<PlanAction> executePlanner() throws IOException, InterruptedException {
            String mainPath = System.getProperty("user.dir");
            Path pathPDDL = Paths.get(mainPath, "pddl").toAbsolutePath();

            logger.info("Ejecutando Fast Downward desde Docker...");
            logger.info("Carpeta PDDL: {}", pathPDDL);

            Process process = getProcess(pathPDDL);

            boolean finished;
            try {
                  finished = process.waitFor(20, TimeUnit.SECONDS);

                  if (!finished) {
                        process.destroyForcibly();
                        finished = process.waitFor(5, TimeUnit.SECONDS);
                  }
            } catch (InterruptedException e) {
                  process.destroyForcibly();
                  Thread.currentThread().interrupt();
                  throw e;
            } finally {
                  if (process.isAlive()) {
                        process.destroyForcibly();
                  }
            }

            int codeOut = finished ? process.exitValue() : -1;
            return interpretResult(finished, codeOut);
      }

      private static Process getProcess(Path pathPDDL) throws IOException {
            String[] command = {
                    "docker", // NOSONAR - proyecto de un solo usuario en máquina local;
                    "run", "--rm",
                    "-v", pathPDDL + ":/pddl",
                    "aibasel/downward:latest",
                    "--alias", "lama-first",
                    "--plan-file", "/pddl/sas_plan",
                    "/pddl/domain.pddl",
                    "/pddl/problem.pddl"
            };

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.inheritIO();

            Process process;
            try {
                  process = pb.start();
            } catch (IOException e) {
                  throw new IOException("No se pudo ejecutar Docker. Verifica que esté instalado y disponible en el PATH del sistema.", e);
            }
            return process;
      }

      List<PlanAction> interpretResult(boolean finished, int codeOut) throws IOException {
            if (!finished) {
                  logger.error("Timeout: Fast Downward no respondió en 20s. " +
                          "Verifica que la imagen Docker esté descargada y que el dominio exista o no tenga algun error de sintaxis.");
                  return List.of();
            }

            if (codeOut != 0) {
                  logger.error("Error (codigo: {})",codeOut);
                  return List.of();
            }

            logger.info("Planificacion completada exitosamente!");
            return planParser.readPlan();
      }
}
