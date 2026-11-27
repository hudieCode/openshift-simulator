package io.github.viridianapachecoperez.model;

public class Pod {
    private String podName;
    private PodState state;
    private String assignedNode;
    private boolean startUpReady;

    public Pod(String podName, PodState state, String assignedNode) {
        this.podName = podName;
        this.state = state;
        this.assignedNode = assignedNode;
        this.startUpReady = false;
    }

    public String getPodName() { return podName; }
    public PodState getState() { return state; }
    public void setState(PodState state) { this.state = state; }
    public String getAssignedNode() { return assignedNode; }
    public void setAssignedNode(String assignedNode) { this.assignedNode = assignedNode; }
    public boolean isStartUpReady() { return startUpReady; }
    public void setStartUpReady(boolean startUpReady) { this.startUpReady = startUpReady; }

    @Override
    public String toString() {
        return podName + " [" + state + (startUpReady ? ", ready" : "") +
                (assignedNode != null ? ", @" + assignedNode : ", sin nodo") + "]";
    }
}
