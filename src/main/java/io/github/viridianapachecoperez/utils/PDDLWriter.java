package io.github.viridianapachecoperez.utils;

import io.github.viridianapachecoperez.model.PodAssignedNode;
import io.github.viridianapachecoperez.pddl.InitData;

import java.io.PrintWriter;
import java.util.List;

public class PDDLWriter {

    public void writeObjects(PrintWriter writer, List<String> data){
        writer.print("        ");
        for(String element : data){
            writer.print(element + " ");
        }
    }

    public void writeInit(PrintWriter writer, InitData initData){
        for(PodAssignedNode assigned : initData.listAssigned()){
            writer.println("        (assigned-to " + assigned.getPod() + " " + assigned.getNode() + ")");
        }
        writer.println();

        if(!initData.listRunning().isEmpty()){
            getState(writer, initData.listRunning(), "running-state");
        }
        if(!initData.listFailed().isEmpty()){
            getState(writer, initData.listFailed(), "failed-state");
        }
        if(!initData.listBound().isEmpty()){
            getState(writer, initData.listBound(), "bound-state");
        }

        writer.println();
        if(!initData.listReady().isEmpty()){
            getState(writer, initData.listReady(), "ready-state");
        }
        if(!initData.listNotReady().isEmpty()){
            getNotReady(writer, initData.listNotReady(), "ready-state");
        }
    }

    public void getState(PrintWriter writer, List<String> list, String state){
        if(!list.isEmpty()){
            for(String element : list){
                writer.println("        (" + state + " " + element + ")");
            }
        }
    }

    private void getNotReady(PrintWriter writer, List<String> list, String state){
        for(String element : list){
            writer.println("        (not");
            writer.print("    ");
            writer.println("        (" + state + " " + element + ")");
            writer.println("        )");
        }
    }
}
