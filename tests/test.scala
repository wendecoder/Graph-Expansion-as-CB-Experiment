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
  println(s"G = $g2")
  println(s"D = $d")
  println(s"S = $s")
  println(s"edges(G’) = ${edges(g2)}")

// GTensor(
//   GTensor(
//     GTensor(
//       GTensor(
//         GTensor(
//           GTensor(
//             GTensor(GNil,
//               GTensor(
//                 GTensor(
//                   GTensor(GVertex(Vertex(VarName(mammal)),GNil),GVertex(Vertex(VarName(bird)),GNil)),
//                   GVertex(Vertex(VarName(animal)),GNil)
//                 ),
//                 GTensor(
//                   GEdgeAnon(Binding(_,Vertex(VarName(mammal)),GNil),Binding(_,Vertex(VarName(animal)),GNil)),
//                   GEdgeAnon(Binding(_,Vertex(VarName(bird)),GNil),Binding(_,Vertex(VarName(animal)),GNil))
//                 )
//               )
//             ),
//             GVertex(Vertex(QuoteGraph(GTensor(GVertex(Vertex(VarName(mammal)),GNil),GVertex(Vertex(VarName(bird)),GNil)))),GNil)
//           ),
//           GVertex(Vertex(QuoteGraph(GTensor(GVertex(Vertex(VarName(bird)),GNil),GVertex(Vertex(VarName(mammal)),GNil)))),GNil)
//         ),
//         GNil
//       ),
//       GTensor(
//         GNil,
//         GEdgeAnon(
//           Binding(_anon,Vertex(QuoteGraph(GTensor(GVertex(Vertex(VarName(mammal)),GNil),GVertex(Vertex(VarName(bird)),GNil)))),GNil),
//           Binding(_anon,Vertex(VarName(animal)),GNil)
//         )
//       )
//     ),
//     GNil
//   ),
//   GTensor(
//     GNil,
//     GEdgeAnon(
//       Binding(_anon,Vertex(QuoteGraph(GTensor(GVertex(Vertex(VarName(bird)),GNil),GVertex(Vertex(VarName(mammal)),GNil)))),GNil),
//       Binding(_anon,Vertex(VarName(animal)),GNil)
//     )
//   )
// )
