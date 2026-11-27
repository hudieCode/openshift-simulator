package io.github.viridianapachecoperez.utils;

import io.github.viridianapachecoperez.model.PodAssignedNode;
import io.github.viridianapachecoperez.pddl.InitData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class PDDLWriterTest {

    @Test
    void writeObjectsTest() {
        // Given
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        PDDLWriter pddlWriter = new PDDLWriter();
        List<String> nodos = List.of("node1", "node2");

        // When
        pddlWriter.writeObjects(writer, nodos);
        writer.flush(); // importante: asegura que el buffer se vuelque al StringWriter

        // Then
        String resultado = stringWriter.toString();
        assertTrue(resultado.contains("node1"));
        assertTrue(resultado.contains("node2"));
    }

    @Test
    void writeInitTest() {
        // Given
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        PDDLWriter pddlWriter = new PDDLWriter();
        List<PodAssignedNode> listAssigned = List.of(
                new PodAssignedNode("pod1", "node1"),
                new PodAssignedNode("pod2", "node1"),
                new PodAssignedNode("pod3", "node2"),
                new PodAssignedNode("pod4", "node2")
        );
        List<String> listRunning = List.of("pod1", "pod3");
        List<String> listFailed = List.of("pod2");
        List<String> listBound = List.of("pod4");
        List<String> listReady = List.of("node1");
        List<String> listNotReady = List.of("node2");
        InitData initData = new InitData(listAssigned, listRunning, listFailed, listBound, listReady, listNotReady);

        //When
        pddlWriter.writeInit(writer, initData);
        writer.flush();
        // Then
        String resultado = stringWriter.toString();
        assertTrue(resultado.contains("pod1"));
        assertTrue(resultado.contains("pod4"));
    }

    @Test
    void writeInitBlankTest() {
        // Given
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        PDDLWriter pddlWriter = new PDDLWriter();
        List<PodAssignedNode> listAssigned = List.of(
                new PodAssignedNode("pod1", "node1"),
                new PodAssignedNode("pod2", "node1"),
                new PodAssignedNode("pod3", "node2"),
                new PodAssignedNode("pod4", "node2")
        );
        List<String> listRunning = new ArrayList<>();
        List<String> listFailed = new ArrayList<>();
        List<String> listBound = new ArrayList<>();
        List<String> listReady = new ArrayList<>();
        List<String> listNotReady = new ArrayList<>();
        InitData initData = new InitData(listAssigned, listRunning, listFailed, listBound, listReady, listNotReady);

        //When
        pddlWriter.writeInit(writer, initData);
        writer.flush();
        pddlWriter.getState(writer, listReady, "ready");
        // Then
        String resultado = stringWriter.toString();
        assertTrue(resultado.contains("pod1"));
        assertTrue(resultado.contains("pod4"));
    }
}