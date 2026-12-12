import java.util.PriorityQueue
import java.util.regex.Pattern

private data class Dir(val dr: Int, val dc: Int) {
    fun opposite(): Dir = Dir(-dr, -dc)
}

private data class Pos(val r: Int, val c: Int)

private data class CellDir(val r: Int, val c: Int, val d: Dir)

private data class RoomPair(val recursive: Map<Pos, Char>, val mundane: Map<Pos, Char>)

private val DIRS = listOf(
    Dir(-1, 0),
    Dir(1, 0),
    Dir(0, -1),
    Dir(0, 1),
)

private fun parseRoom(s: String): Map<Pos, Char> {
    val map = mutableMapOf<Pos, Char>()
    s.split("\n").forEachIndexed { r, rawLine ->
        val ln = rawLine.trimEnd('\r')
        ln.forEachIndexed { c, ch ->
            map[Pos(r, c)] = ch
        }
    }
    return map
}

private fun <T> dijkstraDistances(
    adj: Map<T, List<Pair<T, Long>>>,
    start: T,
): Map<T, Long> {
    val dist = mutableMapOf<T, Long>(start to 0L)
    val pq = PriorityQueue<Pair<T, Long>>(compareBy { it.second })
    pq.add(start to 0L)

    while (pq.isNotEmpty()) {
        val (u, d) = pq.poll()
        val best = dist[u] ?: continue
        if (d > best) continue

        for ((v, w) in adj[u].orEmpty()) {
            val nd = d + w
            if (nd < (dist[v] ?: Long.MAX_VALUE)) {
                dist[v] = nd
                pq.add(v to nd)
            }
        }
    }
    return dist
}

private fun <T> distances(
    nodes: Set<T>,
    adj: Map<T, List<Pair<T, Long>>>,
    doors: Map<Dir, T>,
): Map<Pair<Dir, Dir>, Long> {
    val allNodes = nodes + doors.values
    val fullAdj: Map<T, List<Pair<T, Long>>> = buildMap {
        for (node in allNodes) {
            put(node, adj[node].orEmpty().toMutableList())
        }
    }

    val result = mutableMapOf<Pair<Dir, Dir>, Long>()
    for ((d1, u) in doors) {
        val distMap = dijkstraDistances(fullAdj, u)
        for ((d2, v) in doors) {
            if (d1 != d2 && v in distMap) {
                result[d1 to d2] = distMap.getValue(v)
            }
        }
    }
    return result
}

private fun <T> addUndirectedEdge(
    adj: MutableMap<T, MutableList<Pair<T, Long>>>,
    u: T,
    v: T,
    weight: Long,
) {
    adj.computeIfAbsent(u) { mutableListOf() }.add(v to weight)
    adj.computeIfAbsent(v) { mutableListOf() }.add(u to weight)
}

fun main() {
    val input = generateSequence(::readLine).joinToString("\n").trim()

    val pattern = Pattern.compile("""Room "(.)":\n\n(.*?)\n\n(.*?)(?:\n\n|\z)""", Pattern.DOTALL)
    val matcher = pattern.matcher(input)

    val rooms = mutableMapOf<Char, RoomPair>()
    while (matcher.find()) {
        val name = matcher.group(1)[0]
        val recursive = parseRoom(matcher.group(2))
        val mundane = parseRoom(matcher.group(3))
        rooms[name] = RoomPair(recursive, mundane)
    }

    // Every room should have the same size, regardless of mode.
    val n = rooms.getValue('T').recursive.keys.maxOf { it.r } + 1
    fun doorway(dr: Int, dc: Int): Pos = Pos(n / 2 * (1 + dr), n / 2 * (1 + dc))

    // Find the distances between the doorways of the mundane rooms.
    var dists: Map<Char, Map<Pair<Dir, Dir>, Long>> = buildMap {
        for ((name, pair) in rooms) {
            val mundane = pair.mundane
            val validNodes = (0 until n).flatMap { r ->
                (0 until n).map { c -> Pos(r, c) }
            }.filter { pos -> mundane[pos] != '#' }.toSet()

            val adj = mutableMapOf<Pos, MutableList<Pair<Pos, Long>>>()
            for (pos in validNodes) {
                for (d in DIRS) {
                    val nxt = Pos(pos.r + d.dr, pos.c + d.dc)
                    if (nxt in validNodes) {
                        addUndirectedEdge(adj, pos, nxt, 1L)
                    }
                }
            }

            val doorMap = DIRS.associateWith { d -> doorway(d.dr, d.dc) }
            put(name, distances(validNodes, adj, doorMap))
        }
    }

    // Naive recursion across levels.
    repeat(1 + 8) {
        val dists0 = mutableMapOf<Char, Map<Pair<Dir, Dir>, Long>>()
        for ((name, pair) in rooms) {
            val recursive = pair.recursive
            val nodes = mutableSetOf<CellDir>()
            val adj = mutableMapOf<CellDir, MutableList<Pair<CellDir, Long>>>()

            for ((pos, ch) in recursive) {
                val subDists = dists.getValue(ch)
                for ((doorPair, d) in subDists) {
                    val (d1, d2) = doorPair
                    val u = CellDir(pos.r, pos.c, d1)
                    val v = CellDir(pos.r, pos.c, d2)
                    nodes.add(u)
                    nodes.add(v)
                    addUndirectedEdge(adj, u, v, d)
                }
            }

            for ((pos, ch) in recursive) {
                val subDists = dists.getValue(ch)
                for (d in DIRS) {
                    val neighborPos = Pos(pos.r + d.dr, pos.c + d.dc)
                    if (neighborPos in recursive) {
                        val u = CellDir(pos.r, pos.c, d)
                        val v = CellDir(neighborPos.r, neighborPos.c, d.opposite())
                        nodes.add(u)
                        nodes.add(v)
                        addUndirectedEdge(adj, u, v, 1L)
                    } else {
                        val canEnterFromDoor = subDists.keys.none { (d1, _) -> d1 == d }
                        check(pos == doorway(d.dr, d.dc) || canEnterFromDoor) {
                            "This room can be entered from an unexpected place!"
                        }
                    }
                }
            }

            val doorMap = DIRS.associateWith { d ->
                val dw = doorway(d.dr, d.dc)
                CellDir(dw.r, dw.c, d)
            }
            dists0[name] = distances(nodes, adj, doorMap)
        }
        dists = dists0
    }

    val part1: Long = dists.getValue('T')[Dir(0, -1) to Dir(0, 1)]
        ?: error("No path found for Part 1")
    println("Part 1: $part1")
    println("Part 2: Deliver the Supplies")
}