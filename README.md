# OpenShift Simulator

A Java simulator that plans the behavior of pods and nodes (OpenShift/Kubernates) according to their states. It uses PDDL (Planning Domain Definition Language) and the Fast Downward planner.

## How does it work?

1. The simulator reads a JSON file.
2. It validates the file structure. If a required part is missing, the program reports it.
3. It checks that every pod and node used in `init` and `goal` is declared in `objects`. Also it checks every pod must start as running, failed or bound.
4. If everything is valid, it generates the `problem.pddl` file.
5. It runs Fast Downward (in Docker) with `domain.pddl` and `problem.pddl`. The planner writes the solution to `sas_plan`.
6. If a plan is found, the program reads it and translates each action into a readable step.
7. Finally, the simulator prints the steps needed to reach the goal state for the pods and nodes.

### Example output

```text
INFO  i.g.v.p.FastDownwardPlanner - Planificacion completada exitosamente!
INFO  i.g.v.s.SimulationRunner - INICIO de Simulacion
INFO  i.g.v.s.SimulationRunner - Paso 1: pod4 reprogramado de node2 a node1
...
INFO  i.g.v.s.SimulationRunner - FIN de Simulacion
```

## Requirements

- Java 21
- Docker (installed and running)
- IntelliJ IDEA (with Maven support)

## How to run it

1. Make sure Docker is running.
2. Open the project in IntelliJ and let it import the Maven dependencies.
3. Run the `RunApplication` class.

> **Note:** the first run downloads the Fast Downward Docker image, so it can
> take longer. If you see a timeout message, run the program again.

## JSON input structure

```json
{
    "objects": {
        "node":["node1", "node2"],
        "pod":["pod1", "pod2", "pod3", "pod4"]
    },
    "init":{
        "assigned":[
            ["pod1", "node1"],
            ["pod2", "node1"],
            ["pod3", "node2"],
            ["pod4", "node2"]
        ],
        "running":["pod1", "pod3"],
        "failed": ["pod2"],
        "bound": ["pod4"],
        "ready": ["node1"],
        "notReady": ["node2"]
    },
    "goal":{
        "ready": ["node1"],
        "running": ["pod1", "pod2", "pod3", "pod4"]
    }
}
```

- `objects`: all the nodes and pods that exist in the simulation.
- `init`: the initial state of the pods and nodes.
  - `assigned`: which pod is assigned to which node.
  - `running`, `failed`, `bound`: pods in that initial state.
  - `ready`, `notReady`: nodes in that initial state.
- `goal`: the final state we want to reach.
  - `ready`: nodes that must be ready.
  - `running`: pods that must be running.

## About me
Viridiana Pacheco Pérez
💼 LinkedIn: https://www.linkedin.com/in/viridiana-pacheco-perez/ 📧 Email: viridianapachecop.0625@gmail.com
