package io.github.viridianapachecoperez.pddl;

import io.github.viridianapachecoperez.model.PlanAction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PlanParser {

    public List<PlanAction> readPlan() throws IOException {
        Path planPath = Paths.get("pddl", "sas_plan");
        return readPlan(planPath);
    }

    public List<PlanAction> readPlan(Path planPath) throws IOException {

        List<PlanAction> actions = new ArrayList<>();
        List<String> lines = Files.readAllLines(planPath);

        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty() || trimmedLine.startsWith(";")) {
                continue;
            }
            actions.add(fromLine(trimmedLine));
        }
        return actions;
    }

    private PlanAction fromLine(String line){
        String clean = line.trim().replace("(", "").replace(")", "");
        String[] data = clean.split("\\s+");
        return new PlanAction(data[0], Arrays.asList(data).subList(1, data.length));
    }
}
