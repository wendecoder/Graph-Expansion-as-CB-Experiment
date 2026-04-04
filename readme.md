# Graph Expansion as a Concept Blending Approach

This repository experiments with graph expansions as a concept blending approach. The overall goal is to create expanded graphs that preserve the tensor monoidality of the graph category while reducing the diameter, enabling better connectivity and concept blending. Expansions are achieved not by simply adding new vertices and edges, but by merging original pairs of nodes and creating two new nodes that are quoted tensor products of the original nodes (e.g., for original nodes m and f, the new nodes are @(m ⊗ f) and @(f ⊗ m), where @ denotes quoting and ⊗ denotes the tensor product). This process introduces new vertices and edges, measured by changes in graph diameter and shortest paths between seed vertices.

## Overview

The project includes several experiments applying graph expansion on finite directed graphs:

- **Strongly Connected Directed Graphs**: Experiments on fully connected graphs to observe diameter reduction.
- **Weakly Connected Directed Graphs**: Experiments on partially connected graphs to see if expansions bridge disconnected components.

The diameter change is interpreted as blended concepts creating bridges between previously distant concepts. The key challenge is ensuring the expanded graphs maintain tensor monoidality in the graph category. Upcoming experiments will validate this preservation while achieving diameter reduction.

## Implemented Experiments

### Experiment 1: Strongly Connected Graph Expansion
- **Description**: Expands a strongly connected directed graph with 10 vertices and 30 edges.
- **How it works**: Performs multiple passes of expansions using initial pairs, then cascades to new vertices from each pass.
- **Expected Result**: Decrement in diameter, indicating better connectivity and concept blending.
- **Assets**: <a href="assets/strongly_con_directed_graph_visualization.html" target="_blank">View Experiment 1 Visualization</a> - Interactive visualization of the graph structure.

### Experiment 2: Weakly Connected Graph Expansion
- **Description**: Expands a weakly connected directed graph with 10 vertices and 30 edges.
- **How it works**: Similar to Experiment 1, but on a graph with disconnected components.
- **Expected Result**: Potential diameter reduction or increase in max finite paths, showing bridging effects.
- **Assets**: <a href="assets/weekly_con_directed_graph_exp_visualization.html" target="_blank">View Experiment 2 Visualization</a> - Visualization of the weakly connected graph expansions.

## Upcoming Experiments

- Validation of tensor monoidality preservation in expanded graphs.
- Further analysis on category-theoretic properties.

## Setup and Usage

### Prerequisites
- Linux or macOS
- Bash shell

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/graph_expansion_blending.git
   cd graph_expansion_blending
   ```

2. Run the setup script to install dependencies:
   ```bash
   ./setup.sh
   ```
   This installs Scala CLI for compiling and running the Scala code.

### Compilation

Compile the project:
```bash
scala-cli compile experiments/experiment1.scala src/*.scala kb/*.scala
```

### Running Experiments

Run Experiment 1 with default 3 passes:
```bash
scala-cli run . --main-class Experiment1
```

Run Experiment 1 with custom number of passes (e.g., 2):
```bash
scala-cli run . --main-class Experiment1 -- 2
```

Run Experiment 2:
```bash
scala-cli run . --main-class Experiment2 -- <num_passes>
```

Detailed logs are written to `logs/experiment1.log` and `logs/experiment2.log`.
