import Graph.*
import GraphOps.*
import scala.io.Source
import scala.util.Using
import java.io.PrintWriter

object Experiment2:

  private val seedNodeNames = List(
    "Biology",
    "Medicine",
    "Chemistry",
    "Ecology",
    "Physics",
    "Engineering",
    "Mathematics",
    "Computing",
    "DataScience",
    "Ethics"
  )

  private val pairingNames = List(
    ("Biology", "Medicine"),
    ("Chemistry", "Ecology"),
    ("Physics", "Engineering"),
    ("Mathematics", "Computing"),
    ("DataScience", "Ethics"),
  )

  def parseTriples(path: String): Seq[(String, String, String)] =
    Using.resource(Source.fromFile(path, "UTF-8")) { src =>
      src.getLines().map(_.trim).filter(line => line.nonEmpty && !line.startsWith(";")).flatMap { line =>
        line match
          case triple if triple.startsWith("(") && triple.endsWith(")") =>
            val parts = triple.substring(1, triple.length - 1).split(" ")
            if parts.length == 3 then Some((parts(0), parts(1), parts(2))) else None
          case _ => None
      }.toList
    }

  def buildGraph(path: String): Graph = MettaGraphBuilder.buildGraphFromFile(path)

  def vertexName(v: Vertex): String = v.name match
    case Name.VarName(id) => id
    case Name.Wildcard => "_"
    case Name.GraphName(id) => id
    case Name.QuoteGraph(g) => s"tensor(${vertices(g).map(vertexName).toSet.mkString(",")})"
    case Name.QuoteVertex(v) => vertexName(v)

  def edgeLabel(label: Option[Name]): String = label match
    case Some(Name.VarName(id)) => id
    case Some(Name.GraphName(id)) => id
    case Some(Name.QuoteGraph(_)) => "<quoted-graph>"
    case Some(Name.QuoteVertex(_)) => "<quoted-vertex>"
    case Some(Name.Wildcard) => "_"
    case None => "anon"

  def edgeString(edge: Edge): String =
    s"${vertexName(edge.src)} -[${edgeLabel(edge.label)}]-> ${vertexName(edge.tgt)}"

  def findVertex(g: Graph, name: String): Option[Vertex] =
    vertices(g).find(vertexName(_) == name)

  def adjacency(g: Graph): Map[Vertex, Set[Vertex]] =
    edges(g).groupMap(_.src)(_.tgt).view.mapValues(_.toSet).toMap.withDefaultValue(Set.empty)

  def bfsDistances(start: Vertex, adj: Map[Vertex, Set[Vertex]]): Map[Vertex, Int] =
    var dist = Map(start -> 0)
    var queue = List(start)
    while queue.nonEmpty do
      val current = queue.head
      queue = queue.tail
      val d = dist(current)
      for next <- adj(current) do
        if !dist.contains(next) then
          dist += (next -> (d + 1))
          queue = queue :+ next
    dist

  def shortestPathLength(start: Vertex, target: Vertex, adj: Map[Vertex, Set[Vertex]]): Option[Int] =
    if start == target then Some(0)
    else bfsDistances(start, adj).get(target)

  def shortestDistances(g: Graph, nodes: Seq[Vertex]): Map[(Vertex, Vertex), Option[Int]] =
    val adj = adjacency(g)
    nodes.flatMap { src =>
      nodes.map { tgt =>
        (src, tgt) -> shortestPathLength(src, tgt, adj)
      }
    }.toMap

  def graphDiameter(g: Graph): (Option[Int], Int) =
    val verts = vertices(g).toSeq
    val adj = adjacency(g)
    var maxFinite = 0
    var fullyConnected = true
    for src <- verts do
      val dist = bfsDistances(src, adj)
      if dist.size != verts.size then fullyConnected = false
      dist.values.maxOption.foreach { d => if d > maxFinite then maxFinite = d }
    if fullyConnected then (Some(maxFinite), maxFinite) else (None, maxFinite)

  def formatDistance(d: Option[Int]): String = d.map(_.toString).getOrElse("∞")

  def formatDiameter(diameter: (Option[Int], Int)): String = diameter match
    case (Some(value), _) => value.toString
    case (None, maxFinite) => s"∞ (max finite = $maxFinite)"

  def improvedPairs(base: Map[(Vertex, Vertex), Option[Int]], next: Map[(Vertex, Vertex), Option[Int]], nodes: Seq[Vertex]): Seq[(Vertex, Vertex, Int, Int)] =
    nodes.flatMap { src =>
      nodes.flatMap { tgt =>
        (base((src, tgt)), next((src, tgt))) match
          case (Some(oldDist), Some(newDist)) if newDist < oldDist => Some((src, tgt, oldDist, newDist))
          case _ => None
      }
    }

  def makePairs(g: Graph): Seq[(Vertex, Vertex)] =
    pairingNames.flatMap { case (a, b) =>
      for
        src <- findVertex(g, a)
        tgt <- findVertex(g, b)
      yield (src, tgt)
    }

  def expandWithDiff(g: Graph, m: Vertex, f: Vertex): (Graph, Set[Vertex], Set[Edge], Vertex, Vertex) =
    val beforeVerts = vertices(g)
    val beforeEdges = edges(g)
    val (expanded, d, s) = GraphOps.expand(g, m, f)
    val newVerts = vertices(expanded) -- beforeVerts
    val newEdges = edges(expanded) -- beforeEdges
    (expanded, newVerts, newEdges, d, s)

  def runExperiment(numPasses: Int): Unit =
    val writer = new PrintWriter("logs/experiment2.log")
    try
      val path = "kb/experiment2_kb.metta"
      val g = buildGraph(path)
      val seedVertices = seedNodeNames.flatMap(name => findVertex(g, name))
      if seedVertices.size != seedNodeNames.size then
        println(s"Missing seed vertices: expected ${seedNodeNames.size}, found ${seedVertices.size}")
        println(s"found = ${seedVertices.map(vertexName).mkString(", ")}")
      println(s"G vertices = ${vertices(g).size}, edges = ${edges(g).size}")
      println(s"G diameter = ${formatDiameter(graphDiameter(g))}")

      val initialPairs = makePairs(g)
      println(s"Using ${initialPairs.size} initial expansion pairs: ${initialPairs.map((m, f) => s"${vertexName(m)}->${vertexName(f)}").mkString(", ")}")

      var currentG = g
      var currentPairs = initialPairs
      val initialDistances = shortestDistances(g, seedVertices)

      for pass <- 1 to numPasses do
        val passName = if pass == 1 then "G'" else s"G${"'" * pass}"
        var nextPairs = List.empty[(Vertex, Vertex)]
        for ((m, f), idx) <- currentPairs.zipWithIndex do
          val beforeDiameter = graphDiameter(currentG)
          val beforeDistances = shortestDistances(currentG, seedVertices)
          val (expanded, newVerts, newEdges, d, s) = expandWithDiff(currentG, m, f)
          val afterDiameter = graphDiameter(expanded)
          val afterDistances = shortestDistances(expanded, seedVertices)
          val improvements = improvedPairs(beforeDistances, afterDistances, seedVertices)

          writer.println(s"\n--- Pass $pass expansion step ${idx + 1}: ${vertexName(m)} -> ${vertexName(f)} ---")
          writer.println(s"new nodes (${newVerts.size}): ${newVerts.map(vertexName).mkString(", ")}")
          writer.println(s"new edges (${newEdges.size}):")
          newEdges.foreach(e => writer.println(s"  ${edgeString(e)}"))

          println(s"\n--- Pass $pass expansion step ${idx + 1}: ${vertexName(m)} -> ${vertexName(f)} ---")
          println(s"new nodes (${newVerts.size}), new edges (${newEdges.size})")
          println(s"diameter before = ${formatDiameter(beforeDiameter)}, after = ${formatDiameter(afterDiameter)}")
          if improvements.nonEmpty then
            println(s"shortest paths decreased for ${improvements.size} seed pairs:")
            improvements.foreach { case (src, tgt, oldDist, newDist) =>
              println(s"  ${vertexName(src)} -> ${vertexName(tgt)}: ${oldDist} -> ${newDist}")
            }
          else println("no seed pair shortest path decreased")

          currentG = expanded
          nextPairs = nextPairs :+ (d, m) :+ (s, f)
        val afterPassDistances = shortestDistances(currentG, seedVertices)
        println(s"\nAfter pass $pass ($passName): vertices=${vertices(currentG).size}, edges=${edges(currentG).size}, diameter=${formatDiameter(graphDiameter(currentG))}")
        if pass < numPasses then currentPairs = nextPairs

      val finalDistances = shortestDistances(currentG, seedVertices)
      val totalImprovedPairs = improvedPairs(initialDistances, finalDistances, seedVertices).size
      val initialDiameter = graphDiameter(g)._1.getOrElse(Int.MaxValue)
      val finalDiameter = graphDiameter(currentG)._1.getOrElse(Int.MaxValue)
      val diameterImprovement = if initialDiameter == Int.MaxValue || finalDiameter == Int.MaxValue then 0 else initialDiameter - finalDiameter

      println(s"Total improved seed pairs from G to ${"G" + ("'" * numPasses)} = $totalImprovedPairs")
      println(s"Diameter improvement from G to ${"G" + ("'" * numPasses)} = $diameterImprovement (from ${formatDiameter(graphDiameter(g))} to ${formatDiameter(graphDiameter(currentG))})")
    finally
      writer.close()

  def main(args: Array[String]): Unit =
    val numPasses = if args.length > 0 then args(0).toIntOption.getOrElse(3) else 3
    runExperiment(numPasses)
