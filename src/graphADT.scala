// package Graph

// --- Names ---
enum Name:
  case Wildcard
  case VarName(id: String)
  case GraphName(id: String)
  case QuoteGraph(g: Graph)
  case QuoteVertex(v: Vertex)

// --- Vertices ---
case class Vertex(name: Name)

// --- Bindings ---
case class Binding(varName: String, vertex: Vertex, body: Graph)

// --- Graph ADT ---
enum Graph:
  case GNil
  case GVertex(vertex: Vertex, rest: Graph)
  case GEdgeAnon(src: Binding, tgt: Binding)
  case GEdgeNamed(label: Name, src: Binding, tgt: Binding)
  case GTensor(left: Graph, right: Graph)
  case GSubgraph(varName: String, sub: Graph, body: Graph)
  case GRuleAnon(lhs: Graph, rhs: Graph)
  case GRuleNamed(label: Name, lhs: Graph, rhs: Graph)
