package io.github.viridianapachecoperez.utils;

import io.github.viridianapachecoperez.model.PodAssignedNode;
import tools.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

public class JSONValidator {
    private static final String OBJECTS  = "objects";

    public void validateFileStructure(JsonNode node){
        requireNonEmptyField(node, OBJECTS);
        requireNonEmptyField(node, "init");
        requireNonEmptyField(node, "goal");

        requireNonEmptyField(node.get(OBJECTS), "pod");
        requireNonEmptyField(node.get(OBJECTS), "node");
        requirePresentField(node.get("init"), "assigned", "init");

        requirePresentField(node.get("init"), "running", "init");
        requirePresentField(node.get("init"), "failed", "init");
        requirePresentField(node.get("init"), "bound", "init");
        requirePresentField(node.get("init"), "ready", "init");
        requirePresentField(node.get("init"), "notReady", "init");
        requirePresentField(node.get("goal"), "ready", "goal");
        requirePresentField(node.get("goal"), "running", "goal");
    }

    public List<String> getJSONNodeData(JsonNode node){
        List<String> list = new ArrayList<>();
        for(JsonNode element : node){
            list.add(element.asText());
        }
        return list;
    }

    public List<PodAssignedNode> getAssignedPods(JsonNode node, List<String> listNodes, List<String> listPods){
        List<PodAssignedNode> list = new ArrayList<>();
        for(JsonNode element : node){
            PodAssignedNode data = new PodAssignedNode(element.get(0).asText(), element.get(1).asText());
            list.add(data);
        }
        return validateAssignedData(list, listNodes, listPods);
    }

    public void validateObjects(JsonNode node, List<String> declaredObjs, String context){
        for(String element : getJSONNodeData(node)){
            if(!declaredObjs.contains(element)){
                throw new IllegalArgumentException("'" + element + "' referenciado en " + context + " no está declarado en objects");
            }
        }
    }

    public void validateInitialStates(List<String> listPods, List<String> listRunning,
                                      List<String> listFailed, List<String> listBound) {
        for (String pod : listPods) {
            int appears = 0;
            if (listRunning.contains(pod)) appears++;
            if (listFailed.contains(pod)) appears++;
            if (listBound.contains(pod)) appears++;

            if (appears == 0) {
                throw new IllegalArgumentException(pod + " no tiene estado inicial: debe estar en init.running, init.failed o init.bound");
            }
            if (appears > 1) {
                throw new IllegalArgumentException(pod + " aparece en más de un estado inicial");
            }
        }
    }

    private List<PodAssignedNode> validateAssignedData(List<PodAssignedNode> assignedList, List<String> listNodes, List<String> listPods){
        for (PodAssignedNode elements : assignedList) {
            if(!listNodes.contains(elements.getNode())){
                throw new IllegalArgumentException(elements.getNode() + " no esta declarado en objects.node");
            }
            if(!listPods.contains(elements.getPod())){
                throw new IllegalArgumentException(elements.getPod() + " no esta declarado en objects.pod");
            }
        }

        return assignedList;
    }

    private void requireNonEmptyField(JsonNode node, String nodeName){
        if(node.get(nodeName) == null || node.get(nodeName).isEmpty()){
            throw new IllegalArgumentException("El campo " + nodeName + " es obligatorio y no debe estar vacio");
        }
    }

    private void requirePresentField(JsonNode node, String nodeName, String nodepath){
        if(node.get(nodeName) == null){
            throw new IllegalArgumentException("El campo " + nodeName + " es obligatorio y debe de ir dentro del nodo padre " + nodepath);
        }
    }

}
