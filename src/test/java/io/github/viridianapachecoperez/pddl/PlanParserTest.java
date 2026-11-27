package io.github.viridianapachecoperez.pddl;

import io.github.viridianapachecoperez.model.PlanAction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlanParserTest {

    PlanParser  planParser = new PlanParser();

    @Test
    void readPlanTest(@TempDir Path tempDir) throws IOException {
        Path planFile = tempDir.resolve("sas_plan");
        Files.writeString(planFile, """
        (move pod1 node1 node2)

        ; comentario que debe ignorarse
        (delete pod1)
        """);

        List<PlanAction> response = planParser.readPlan(planFile);

        assertEquals(2, response.size());
        assertEquals("move", response.get(0).getName());
        assertEquals("delete", response.get(1).getName());
        assertEquals(List.of("pod1", "node1", "node2"), response.get(0).getParams());
        assertEquals(List.of("pod1"), response.get(1).getParams());
    }

}