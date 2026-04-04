import Graph.*

case class Edge(src: Vertex, label: Option[Name], tgt: Vertex)

// --- Edge extractor ---
object GraphOps:

  def resolve(b: Binding): Vertex = b.vertex

  /** Extract all edges from a graph, recursively. */
  def edges(g: Graph): Set[Edge] = g match
    case GNil => Set.empty
    case GVertex(_, rest) => edges(rest)
    case GEdgeAnon(src, tgt) =>
      Set(Edge(resolve(src), None, resolve(tgt)))
    case GEdgeNamed(label, src, tgt) =>
      Set(Edge(resolve(src), Some(label), resolve(tgt)))
    case GTensor(l, r) => edges(l) ++ edges(r)
    case GSubgraph(_, sub, body) => edges(sub) ++ edges(body)
    case GRuleAnon(_, _) => Set.empty
    case GRuleNamed(_, _, _) => Set.empty

  def vertices(g: Graph): Set[Vertex] = g match
    case GNil => Set.empty
    case GVertex(v, rest) => Set(v) ++ vertices(rest)
    case GEdgeAnon(src, tgt) => Set(resolve(src), resolve(tgt))
    case GEdgeNamed(_, src, tgt) => Set(resolve(src), resolve(tgt))
    case GTensor(l, r) => vertices(l) ++ vertices(r)
    case GSubgraph(_, sub, body) => vertices(sub) ++ vertices(body)
    case GRuleAnon(_, _) => Set.empty
    case GRuleNamed(_, _, _) => Set.empty

  // --- Port set computation ---
  def inSrc(v: Vertex, g: Graph): Set[Vertex] =
    edges(g).collect { case Edge(src, _, tgt) if tgt == v => src }

  def outTgt(v: Vertex, g: Graph): Set[Vertex] =
    edges(g).collect { case Edge(src, _, tgt) if src == v => tgt }

    // --- Fresh node generation ---
  def freshPair(m: Vertex, f: Vertex): (Vertex, Vertex) =
    // use semantic Graph for quoting
    val mGraph = GVertex(m, GNil)
    val fGraph = GVertex(f, GNil)
    val d = Vertex(Name.QuoteGraph(GTensor(mGraph, fGraph)))
    val s = Vertex(Name.QuoteGraph(GTensor(fGraph, mGraph)))
    (d, s)

  /**
  * Core expansion:
  expand(G, M, F, D, S)
  *
  * Returns a new graph extending G with fresh nodes D and S whose
  * connectivity crosses the port sets of M and F.
  *
  * Precondition: D and S must not occur in G.
  */
  def expand(
  g: Graph,
  m: Vertex,
  f: Vertex,
  d: Vertex,
  s: Vertex
  ): Graph =
    val isM = inSrc(m, g) // sources of edges into M
    val otM = outTgt(m, g) // targets of edges out of M
    val isF = inSrc(f, g) // sources of edges into F
    val otF = outTgt(f, g) // targets of edges out of F

    // Helper: anonymous binding for a resolved vertex
    def bind(v: Vertex): Binding =
      Binding(varName = "_anon", vertex = v, body = GNil)

    // Build an edge set as a tensor of GEdgeNamed terms using original labels
    def edgeTensor(srcs: Set[Vertex], tgt: Vertex, originalTgt: Vertex, g: Graph): Graph =
      srcs.foldLeft[Graph](GNil) { (acc, src) =>
        val label = edges(g).find(e => e.src == src && e.tgt == originalTgt).map(_.label).getOrElse(None)
        val edgeGraph = if label.isDefined then GEdgeNamed(label.get, bind(src), bind(tgt)) else GEdgeAnon(bind(src), bind(tgt))
        GTensor(acc, edgeGraph)
      }

    def tensorFrom(src: Vertex, tgts: Set[Vertex], originalSrc: Vertex, g: Graph): Graph =
      tgts.foldLeft[Graph](GNil) { (acc, tgt) =>
        val label = edges(g).find(e => e.src == originalSrc && e.tgt == tgt).map(_.label).getOrElse(None)
        val edgeGraph = if label.isDefined then GEdgeNamed(label.get, bind(src), bind(tgt)) else GEdgeAnon(bind(src), bind(tgt))
        GTensor(acc, edgeGraph)
      }

    val edgesIntoD = edgeTensor(isM, d, m, g) // inSrc(M) --> D
    val edgesFromD = tensorFrom(d, otF, f, g) // D --> outTgt(F)
    val edgesIntoS = edgeTensor(isF, s, f, g) // inSrc(F) --> S
    val edgesFromS = tensorFrom(s, otM, m, g) // S --> outTgt(M)

    // Introduce D and S as vertices, then tensor all new edges
    val withD = GVertex(d, GNil)
    val withS = GVertex(s, GNil)

    List(g, withD, withS,
        edgesIntoD, edgesFromD,
        edgesIntoS, edgesFromS)
      .foldLeft[Graph](GNil)(GTensor.apply)

  /**
  * Convenience overload: automatically generates fresh D and S via
  * reflective quoting.
  */
  def expand(g: Graph, m: Vertex, f: Vertex): (Graph, Vertex, Vertex) =
    val (d, s) = freshPair(m, f)
    (expand(g, m, f, d, s), d, s)
