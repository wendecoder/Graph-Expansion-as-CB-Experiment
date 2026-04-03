@main def demo(): Unit =
  import Graph.*
  import GraphOps.*

  val mammal = Vertex(Name.VarName("mammal"))
  val bird   = Vertex(Name.VarName("bird"))
  val animal = Vertex(Name.VarName("animal"))

  def vbind(v: Vertex) = Binding("_", v, Graph.GNil)

  val g: Graph =
    Graph.GTensor(
      Graph.GTensor(
        Graph.GTensor(Graph.GVertex(mammal, Graph.GNil), Graph.GVertex(bird, Graph.GNil)),
        Graph.GVertex(animal, Graph.GNil)
      ),
      Graph.GTensor(
        Graph.GEdgeAnon(vbind(mammal), vbind(animal)),
        Graph.GEdgeAnon(vbind(bird), vbind(animal))
      )
    )

  val (g2, d, s) = expand(g, mammal, bird)
  println(s"G = $g")
  println(s"D = $d")
  println(s"S = $s")
  println(s"edges(G’) = ${edges(g2)}")
