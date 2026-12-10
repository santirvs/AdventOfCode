package AoC2026

/*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.ArrayDeque

data class Point(val x: Int, val y: Int)

val ALL_DIRS = listOf(
    Point(0, 1),
    Point(0, -1),
    Point(1, 0),
    Point(-1, 0)
)

const val INF = Int.MAX_VALUE / 2

fun bfs(st: Point, grid: List<String>): Map<Point, Int> {
    val bfsQ = ArrayDeque<Point>()
    bfsQ.addLast(st)
    val dst = mutableMapOf(st to 0)

    while (bfsQ.isNotEmpty()) {
        val (cx, cy) = bfsQ.removeFirst()
        val currentDist = dst.getValue(Point(cx, cy))

        for ((dx, dy) in ALL_DIRS) {
            val nx = cx + dx
            val ny = cy + dy
            if (nx < 0 || ny < 0 || nx >= grid.size || ny >= grid[0].length || grid[nx][ny] == '#') {
                continue
            }
            val newPt = Point(nx, ny)
            if (newPt !in dst) {
                dst[newPt] = currentDist + 1
                bfsQ.addLast(newPt)
            }
        }
    }
    return dst
}

fun findBestAns(
    n: Int,
    dsts: List<Map<Point, Int>>,
    shelters: List<Point>,
    curBestInit: Int,
    cur: Int,
    idx: Int,
    used: BooleanArray
): Int {
    var curBest = curBestInit
    if (cur >= curBest) {
        return curBest
    }
    if (idx == n) {
        return cur
    }
    for (i in 0 until n) {
        if (used[i]) continue
        val distToShelter = dsts[idx][shelters[i]] ?: INF
        if (distToShelter == INF) continue

        used[i] = true
        val candidate = findBestAns(n, dsts, shelters, curBest, cur + distToShelter, idx + 1, used)
        if (candidate < curBest) {
            curBest = candidate
        }
        used[i] = false
    }
    return curBest
}

fun processGrid(grid: MutableList<String>): Long {
    if (grid.isEmpty()) return 1L

    val robots = mutableListOf<Point>()
    val shelters = mutableListOf<Point>()

    for (i in grid.indices) {
        for (j in grid[i].indices) {
            when (grid[i][j]) {
                '@' -> robots.add(Point(i, j))
                'S' -> shelters.add(Point(i, j))
            }
        }
    }
    check(robots.size == shelters.size) { "El número de robots y refugios no coincide" }

    val dsts = robots.map { robot -> bfs(robot, grid) }
    val bestAns = findBestAns(
        n = robots.size,
        dsts = dsts,
        shelters = shelters,
        curBestInit = INF,
        cur = 0,
        idx = 0,
        used = BooleanArray(robots.size)
    )
    grid.clear()
    return bestAns.toLong()
}

fun main() {
    val reader = BufferedReader(InputStreamReader(System.`in`))
    var ans = 1L
    val grid = mutableListOf<String>()

    reader.forEachLine { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            ans *= processGrid(grid)
        } else {
            grid.add(trimmed)
        }
    }
    ans *= processGrid(grid)

    println(ans)
}

*/
