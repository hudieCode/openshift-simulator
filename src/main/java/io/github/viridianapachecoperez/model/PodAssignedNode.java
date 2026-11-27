package io.github.viridianapachecoperez.model;

public class PodAssignedNode {

    private String pod;
    private String node;

    public PodAssignedNode(String pod, String node){
        this.pod = pod;
        this.node = node;
    }

    public String getPod() {
        return pod;
    }

    public String getNode() {
        return node;
    }
}
