package io.github.viridianapachecoperez.model;

import java.util.List;

public class PlanAction {

    private final String name;
    private final List<String> params;

    public PlanAction(String name, List<String> params) {
        this.name = name;
        this.params = params;
    }

    public String getName() { return name; }
    public List<String> getParams() { return params; }

    @Override
    public String toString() {
        return "(" + name + " " + String.join(" ", params) + ")";
    }
}
