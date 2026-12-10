package AoC2026

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.ArrayDeque
import java.util.PriorityQueue

data class Point(val x: Int, val y: Int)

data class SearchNode(
    val pri: Int,
    val hscore: Int,
    val robots: List<Point>
)

val ALL_DIRS = listOf(
    Point(0, 1),
    Point(0, -1),
    Point(1, 0),
    Point(-1, 0)
)

const val INF = Int.MAX_VALUE / 2

fun bfs(st: Point, grid: List<String>): HashMap<Point, Int> {
    val bfsQ = ArrayDeque<Point>()
    bfsQ.addLast(st)
    val dst = HashMap<Point, Int>()
    dst[st] = 0

    while (bfsQ.isNotEmpty()) {
        val current = bfsQ.removeFirst()
        val cx = current.x
        val cy = current.y
        val currentDist = dst[current] ?: 0

        for (dir in ALL_DIRS) {
            val nx = cx + dir.x
            val ny = cy + dir.y
            if (nx < 0 || ny < 0 || nx >= grid.size || ny >= grid[0].length || grid[nx][ny] == '#') {
                continue
            }
            val newPt = Point(nx, ny)
            if (!dst.containsKey(newPt)) {
                dst[newPt] = currentDist + 1
                bfsQ.addLast(newPt)
            }
        }
    }
    return dst
}

fun findBestAns(
    robots: List<Point>,
    shelterDsts: List<HashMap<Point, Int>>,
    curBestInit: Int,
    cur: Int,
    idx: Int,
    used: BooleanArray
): Int {
    var curBest = curBestInit
    if (cur >= curBest) {
        return curBest
    }
    if (idx == robots.size) {
        return cur
    }
    for (i in robots.indices) {
        if (used[i]) continue
        val d = shelterDsts[idx][robots[i]] ?: INF
        val nextCur = if (d > cur) d else cur
        if (nextCur >= curBest) continue

        used[i] = true
        val candidate = findBestAns(robots, shelterDsts, curBest, nextCur, idx + 1, used)
        if (candidate < curBest) {
            curBest = candidate
        }
        used[i] = false
    }
    return curBest
}

fun compAns(robots: List<Point>, shelterDsts: List<HashMap<Point, Int>>): Int {
    return findBestAns(robots, shelterDsts, INF, 0, 0, BooleanArray(robots.size))
}

fun applyDir(dir: Point, robot: Point, grid: List<String>): Point {
    val nx = robot.x + dir.x
    val ny = robot.y + dir.y
    if (nx < 0 || ny < 0 || nx >= grid.size || ny >= grid[0].length || grid[nx][ny] == '#') {
        return robot
    }
    return Point(nx, ny)
}

fun processGrid(grid: List<String>): Long {
    if (grid.isEmpty()) return 1L

    val robots = ArrayList<Point>()
    val shelters = ArrayList<Point>()

    for (i in grid.indices) {
        for (j in grid[i].indices) {
            when (grid[i][j]) {
                '@' -> robots.add(Point(i, j))
                'S' -> shelters.add(Point(i, j))
            }
        }
    }
    check(robots.size == shelters.size) { "El número de robots y refugios no coincide" }

    val shelterDsts = shelters.map { shelter -> bfs(shelter, grid) }

    val startRobots: List<Point> = robots.toList()
    val dst = HashMap<List<Point>, Int>()
    dst[startRobots] = 0

    val initialH = compAns(startRobots, shelterDsts as List<HashMap<Point, Int>>)
    val fscore = HashMap<List<Point>, Int>()
    fscore[startRobots] = initialH

    val dijkQ = PriorityQueue<SearchNode>(compareBy({ it.pri }, { it.hscore }))
    dijkQ.add(SearchNode(initialH, initialH, startRobots))

    while (dijkQ.isNotEmpty()) {
        val node = dijkQ.poll()
        val pri = node.pri
        val hscore = node.hscore
        val curRobots = node.robots

        if (pri > (fscore[curRobots] ?: INF)) {
            continue
        }
        if (hscore == 0) {
            return pri.toLong()
        }

        val curG = dst[curRobots] ?: INF
        for (dir in ALL_DIRS) {
            val newRobots = curRobots.map { robot -> applyDir(dir, robot, grid) }
            val oldG = dst[newRobots] ?: INF
            if (oldG > curG + 1) {
                val newG = curG + 1
                dst[newRobots] = newG
                val curHscore = compAns(newRobots, shelterDsts)
                val newF = newG + curHscore
                fscore[newRobots] = newF
                dijkQ.add(SearchNode(newF, curHscore, newRobots))
            }
        }
    }

    error("No se encontró solución para la cuadrícula")
}

fun main() {
    val reader = BufferedReader(InputStreamReader(System.`in`))
    var ans = 1L
    val grid = ArrayList<String>()

    reader.forEachLine { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            ans *= processGrid(grid)
            grid.clear()
        } else {
            grid.add(trimmed)
        }
    }
    ans *= processGrid(grid)

    println(ans)
}