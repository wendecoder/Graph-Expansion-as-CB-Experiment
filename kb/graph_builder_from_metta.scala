import Graph.*
import scala.io.Source
import scala.util.{Try, Using}

object MettaGraphBuilder:

  private val tripleRx = """\(\s*([^\s()]+)\s+([^\s()]+)\s+([^\s()]+)\s*\)""".r

  def parseLine(line: String): Option[(String, String, String)] =
    line.trim match
      case tripleRx(rel, subj, obj) => Some((rel, subj, obj))
      case _                        => None

  def loadTriples(path: String): Seq[(String, String, String)] =
    Using.resource(Source.fromFile(path, "UTF-8")) { src =>
      src.getLines().iterator
        .map(_.trim)
        .filter(l => l.nonEmpty && !l.startsWith(";"))
        .flatMap(parseLine)
        .toSeq
    }

  def mkVertex(name: String): Vertex =
    Vertex(Name.VarName(name))

  def mkBinding(v: Vertex): Binding =
    Binding("_", v, GNil)

  def tripleToEdge(rel: String, subj: String, obj: String): Graph =
    GEdgeNamed(Name.VarName(rel), mkBinding(mkVertex(subj)), mkBinding(mkVertex(obj)))

  def graphFromTriples(triples: Seq[(String, String, String)]): Graph =
    val verticesSet = triples.flatMap { case (_, s, o) => Seq(s, o) }.distinct
    val verticesGraph = verticesSet.foldLeft[Graph](GNil) { (acc, name) =>
      GTensor(acc, GVertex(mkVertex(name), GNil))
    }

    val edgesGraph = triples.foldLeft[Graph](GNil) {
      case (acc, (rel, s, o)) => GTensor(acc, tripleToEdge(rel, s, o))
    }

    GTensor(verticesGraph, edgesGraph)

  def buildGraphFromFile(path: String): Graph =
    graphFromTriples(loadTriples(path))


// @main def demoFromMetta(): Unit =
//   import GraphOps.*

//   val path = "knowledge_graph.metta"
//   val g = MettaGraphBuilder.buildGraphFromFile(path)

//   println(s"vertices = ${vertices(g).map(_.name)}")
//   println(s"edges = ${edges(g)}")
