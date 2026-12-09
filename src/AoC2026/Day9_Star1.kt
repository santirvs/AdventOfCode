package AoC2026;

import java.io.File

private const val UP = 1
private const val RIGHT = 2
private const val DOWN = 4
private const val LEFT = 8

private data class Link(
    val node: Int,
    val edge: Int,
    val dir: Int
)

private class Node(
    val r: Int,
    val c: Int,
    val shape: Int,
    var degree: Int = 0,
    val link: Array<Link?> = arrayOfNulls(4)
)

private data class Edge(
    val a: Int,
    val b: Int
)

private class Board(
    val nodes: Array<Node>,
    val edges: Array<Edge>,
    val nNodes: Int,
    val nEdges: Int
)

private data class Undo(
    val slot: IntArray,
    val index: Int,
    val old: Int
)

private data class Frame(
    val edge: Int,
    val node: Int,
    val mark: Int
)

private class Solver(
    val board: Board,
    val loops: Boolean
) {
    val state = IntArray(board.nEdges) // 0 unknown, 1 on, -1 off
    val on = IntArray(board.nNodes)
    val open = IntArray(board.nNodes)
    val end = IntArray(board.nNodes)
    var count = 0

    val trail = ArrayList<Undo>(4096)
    val queue = IntArray(4096) // (edge, value) pairs
    var queueLen = 0

    private val todo = IntArray(board.nNodes)
    private val seen = BooleanArray(board.nNodes)

    init {
        for (i in 0 until board.nNodes) {
            open[i] = board.nodes[i].degree
            end[i] = i
        }
    }

    fun put(arr: IntArray, idx: Int, value: Int) {
        trail.add(Undo(arr, idx, arr[idx]))
        arr[idx] = value
    }

    fun undo(mark: Int) {
        while (trail.size > mark) {
            val u = trail.removeAt(trail.lastIndex)
            u.slot[u.index] = u.old
        }
    }

    fun push(edge: Int, value: Int) {
        // Safe capacity growth; equivalent to xrealloc when full
        val needed = queueLen + 2
        if (needed > queue.size) {
            var newCap = if (queue.isEmpty()) 4096 else queue.size * 2
            while (newCap < needed) newCap *= 2
            val grown = IntArray(newCap)
            queue.copyInto(grown, 0, 0, queueLen)
            return copyAndPush(grown, edge, value)
        }
        queue[queueLen++] = edge
        queue[queueLen++] = value
    }

    private var queueBacking: IntArray? = null

    private fun activeQueue(): IntArray = queueBacking ?: queue

    private fun copyAndPush(grown: IntArray, edge: Int, value: Int) {
        queueBacking = grown
        grown[queueLen++] = edge
        grown[queueLen++] = value
    }

    private fun rules(x: Int): Boolean {
        val used = on[x]
        val free = open[x]
        if (used + free < 2) return false
        if (free != 0 && (used == 2 || used + free == 2)) {
            val n = board.nodes[x]
            val q = activeQueue()
            for (k in 0 until n.degree) {
                val lk = n.link[k]!!
                if (state[lk.edge] == 0) {
                    pushEdge(q, lk.edge, if (used == 2) -1 else 1)
                }
            }
        }
        return true
    }

    private fun pushEdge(current: IntArray, edge: Int, value: Int) {
        val needed = queueLen + 2
        if (needed > current.size) {
            var newCap = if (current.isEmpty()) 4096 else current.size * 2
            while (newCap < needed) newCap *= 2
            val grown = IntArray(newCap)
            current.copyInto(grown, 0, 0, queueLen)
            queueBacking = grown
            grown[queueLen++] = edge
            grown[queueLen++] = value
        } else {
            current[queueLen++] = edge
            current[queueLen++] = value
        }
    }

    private fun propagate(): Boolean {
        val b = board
        while (queueLen > 0) {
            val q = activeQueue()
            val value = q[--queueLen]
            val e = q[--queueLen]
            if (state[e] == value) continue
            if (state[e] != 0) {
                queueLen = 0
                return false
            }

            val x = b.edges[e].a
            val y = b.edges[e].b
            put(state, e, value)
            put(open, x, open[x] - 1)
            put(open, y, open[y] - 1)

            if (value == 1) {
                if (on[x] == 2 || on[y] == 2) {
                    queueLen = 0
                    return false
                }
                put(on, x, on[x] + 1)
                put(on, y, on[y] + 1)
                count += 1
                // Track count via a 1-element array slot so undo() can restore it cleanly
                countSlot[0] = count
            }
            if (!rules(x) || !rules(y)) {
                queueLen = 0
                return false
            }
        }
        return true
    }

    private val countSlot = IntArray(1)

    // Override put/propagate handling for count & loops cleanly below
    fun propagateWithLoops(): Boolean {
        val b = board
        countSlot[0] = count
        while (queueLen > 0) {
            val q = activeQueue()
            val value = q[--queueLen]
            val e = q[--queueLen]
            if (state[e] == value) continue
            if (state[e] != 0) {
                count = countSlot[0]
                queueLen = 0
                return false
            }

            val x = b.edges[e].a
            val y = b.edges[e].b
            put(state, e, value)
            put(open, x, open[x] - 1)
            put(open, y, open[y] - 1)

            if (value == 1) {
                if (on[x] == 2 || on[y] == 2) {
                    count = countSlot[0]
                    queueLen = 0
                    return false
                }
                put(on, x, on[x] + 1)
                put(on, y, on[y] + 1)
                put(countSlot, 0, countSlot[0] + 1)
                count = countSlot[0]

                if (loops) {
                    val ex = end[x]
                    val ey = end[y]
                    if (ex == y) {
                        if (count != b.nNodes) { // loop closed too early
                            count = countSlot[0]
                            queueLen = 0
                            return false
                        }
                    } else {
                        put(end, ex, ey)
                        put(end, ey, ex)
                        if (count + 1 < b.nNodes) { // joining the ends = small loop
                            val n = b.nodes[ex]
                            val curQ = activeQueue()
                            for (k in 0 until n.degree) {
                                val lk = n.link[k]!!
                                if (lk.node == ey && state[lk.edge] == 0) {
                                    pushEdge(curQ, lk.edge, -1)
                                }
                            }
                        }
                    }
                }
            }
            if (!rules(x) || !rules(y)) {
                count = countSlot[0]
                queueLen = 0
                return false
            }
        }
        count = countSlot[0]
        return true
    }

    fun undoAndSyncCount(mark: Int) {
        undo(mark)
        count = countSlot[0]
    }

    fun connected(): Boolean {
        val b = board
        if (b.nNodes == 0) return true
        seen.fill(false, 0, b.nNodes)
        var top = 0
        var reached = 1
        seen[0] = true
        todo[top++] = 0
        while (top > 0) {
            val n = b.nodes[todo[--top]]
            for (k in 0 until n.degree) {
                val l = n.link[k]!!
                if (seen[l.node] || state[l.edge] == -1) continue
                seen[l.node] = true
                reached++
                todo[top++] = l.node
            }
        }
        return reached == b.nNodes
    }

    fun seed(): Boolean {
        val b = board
        for (x in 0 until b.nNodes) {
            val n = b.nodes[x]
            if (n.shape != 0) {
                var sides = 0
                for (k in 0 until n.degree) {
                    val lk = n.link[k]!!
                    sides = sides or lk.dir
                    pushEdge(activeQueue(), lk.edge, if ((n.shape and lk.dir) != 0) 1 else -1)
                }
                if ((n.shape and sides.inv()) != 0) {
                    queueLen = 0
                    return false
                }
            }
            if (!rules(x)) {
                queueLen = 0
                return false
            }
        }
        return propagateWithLoops()
    }

    fun search(): Boolean {
        val b = board
        if (!connected()) return false

        // Each live guess pins down a different tile, so depth <= n_nodes.
        val stack = Array<Frame?>(b.nNodes) { null }
        var depth = 0
        var solved = true
        var lo = 0

        while (true) {
            while (lo < b.nNodes && open[lo] == 0) lo++
            if (lo == b.nNodes) break

            val n = b.nodes[lo]
            var e = -1
            var k = 0
            while (k < n.degree && e < 0) {
                val lk = n.link[k]!!
                if (state[lk.edge] == 0) e = lk.edge
                k++
            }

            stack[depth++] = Frame(e, lo, trail.size)
            pushEdge(activeQueue(), e, 1)
            var ok = propagateWithLoops() && connected()

            while (!ok) {
                if (depth == 0) {
                    solved = false
                    return solved
                }
                val f = stack[--depth]!!
                undoAndSyncCount(f.mark)
                lo = f.node
                pushEdge(activeQueue(), f.edge, -1)
                ok = propagateWithLoops() && connected()
            }
        }
        return solved
    }
}

private fun shapeOf(ch: Char): Int = when (ch) {
    '|' -> UP or DOWN
    '-' -> LEFT or RIGHT
    'F' -> DOWN or RIGHT
    '7' -> DOWN or LEFT
    'L' -> UP or RIGHT
    'J' -> UP or LEFT
    else -> 0
}

private fun costOf(mask: Int): Long = when (mask) {
    UP or DOWN -> 2L
    LEFT or RIGHT -> 3L
    DOWN or RIGHT -> 5L
    DOWN or LEFT -> 7L
    UP or RIGHT -> 11L
    UP or LEFT -> 13L
    else -> 0L
}

private fun parse(text: String): Board {
    val lines = ArrayList<String>()
    var i = 0
    val lenTotal = text.length
    while (i < lenTotal) {
        while (i < lenTotal && (text[i] == '\r' || text[i] == '\n')) i++
        if (i >= lenTotal) break
        val start = i
        while (i < lenTotal && text[i] != '\r' && text[i] != '\n') i++
        lines.add(text.substring(start, i))
        while (i < lenTotal && (text[i] == '\r' || text[i] == '\n')) i++
    }

    val h = lines.size
    val w = lines.maxOfOrNull { it.length } ?: 0

    val id = IntArray(h * w) { -1 }
    val nodesList = ArrayList<Node>(h * w)
    val edgesList = ArrayList<Edge>(h * w * 2)

    for (r in 0 until h) {
        val line = lines[r]
        for (c in 0 until w) {
            id[r * w + c] = -1
            if (c >= line.length || line[c] == '#') continue
            val nodeIdx = nodesList.size
            id[r * w + c] = nodeIdx
            nodesList.add(Node(r = r, c = c, shape = shapeOf(line[c])))
        }
    }

    val nodes = nodesList.toTypedArray()
    val steps = arrayOf(
        intArrayOf(0, 1, RIGHT, LEFT),
        intArrayOf(1, 0, DOWN, UP)
    )

    for (a in nodes.indices) {
        for (k in 0 until 2) {
            val dr = steps[k][0]
            val dc = steps[k][1]
            val here = steps[k][2]
            val there = steps[k][3]
            val r2 = nodes[a].r + dr
            val c2 = nodes[a].c + dc
            if (r2 >= h || c2 >= w || id[r2 * w + c2] < 0) continue
            val o = id[r2 * w + c2]
            val e = edgesList.size
            edgesList.add(Edge(a, o))
            val x = nodes[a]
            val y = nodes[o]
            x.link[x.degree++] = Link(o, e, here)
            y.link[y.degree++] = Link(a, e, there)
        }
    }

    val edges = edgesList.toTypedArray()
    return Board(nodes, edges, nodes.size, edges.size)
}

private fun printTime(s: Solver): Long {
    var total = 0L
    for (x in 0 until s.board.nNodes) {
        if (s.open[x] != 0) continue // shape not pinned down
        val n = s.board.nodes[x]
        var mask = 0
        for (k in 0 until n.degree) {
            val lk = n.link[k]!!
            if (s.state[lk.edge] == 1) {
                mask = mask or lk.dir
            }
        }
        total += costOf(mask) * (1L + n.r.toLong() + 1000L * n.c.toLong())
    }
    return total
}

private fun solve(text: String, loops: Boolean): Long {
    val board = parse(text)
    val s = Solver(board, loops)
    var result = -1L
    if (s.seed() && (!loops || s.search())) {
        result = printTime(s)
    }
    return result
}

private data class ExampleCase(
    val text: String,
    val p1: Long,
    val p2: Long
)

fun main(args: Array<String>) {
    val examples = listOf(
        ExampleCase("...#..\n......\nF...F.\nL..7..\n......\n...#..", 290521L, 662985L),
        ExampleCase("F-7\n|#|\nL-J", 50104L, 50104L),
        ExampleCase(
            "..........\n.|.F..|...\n..|....-..\n...L.F-..J\nL...#...-.\n" +
                    ".....-...|\n..7#L..|..\n|.........\n..||..-.-.\n..........",
            1853455L,
            2663193L
        )
    )

    for ((idx, ex) in examples.withIndex()) {
        val p1 = solve(ex.text, loops = false)
        val p2 = solve(ex.text, loops = true)
        if (p1 != ex.p1 || p2 != ex.p2) {
            System.err.println("example ${idx + 1} failed: got $p1 / $p2")
            kotlin.system.exitProcess(1)
        }
    }

    val path = if (args.isNotEmpty()) args[0] else "./src/AoC2026/Day9_Sample2.txt"
    val file = File(path)
    if (!file.exists() || !file.isFile) {
        System.err.println("$path: No such file or directory")
        kotlin.system.exitProcess(1)
    }
    val text = file.readText()
    println("Part 1: ${solve(text, loops = false)}")
    println("Part 2: ${solve(text, loops = true)}")
}