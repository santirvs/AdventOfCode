package AoC2026;

import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class Coord(val r: Int, val c: Int)

fun main() {
    val reader = BufferedReader(InputStreamReader(System.`in`))

    // Grafo no dirigido: ID de luz -> conjunto de IDs adyacentes
    val adj = mutableMapOf<Int, MutableSet<Int>>()

    var line: String? = reader.readLine()
    while (line != null) {
        val trimmed = line.trim()
        if (trimmed.isNotEmpty()) {
            // Formato esperado: "5-7,6,2"
            val parts = trimmed.split("-")
            val u = parts[0].trim().toInt()
            val neighbors = parts[1].split(",")
            for (rawV in neighbors) {
                val v = rawV.trim().toInt()
                addEdge(adj, u, v)
            }
        }
        line = reader.readLine()
    }

    // 1. Calcular dimension N de la cuadricula N x N
    val totalNodes = adj.size
    val n = sqrt(totalNodes.toDouble()).roundToInt()
    require(n * n == totalNodes) {
        "El numero de nodos ($totalNodes) no forma un cuadrado perfecto."
    }

    // 2. Reconstruir la matriz completa
    val grid = reconstructGrid(adj, n)

    // 3. Parte 1: ID de la luz exactamente en el centro
    val mid = n / 2
    println("Parte 1 - ID luz central: ${grid[mid][mid]}")

    // 4. Parte 2: Mapear cada ID a su coordenada local (r, c)
    val posById = mutableMapOf<Int, Coord>()
    for (r in 0 until n) {
        for (c in 0 until n) {
            posById[grid[r][c]] = Coord(r, c)
        }
    }

    // Coordenadas objetivo del input real:
    // Luz 1 -> (47, 30)
    // Luz 2 -> (29, 59)
    // Luz 3 -> (56, 35)
    // Luz objetivo -> 2026
    val (finalX, finalY) = transformCoordinates(
        posById = posById,
        id1 = 1, x1 = 47L, y1 = 30L,
        id2 = 2, x2 = 29L, y2 = 59L,
        id3 = 3, x3 = 56L, y3 = 35L,
        targetId = 2026
    )
//        val (finalX, finalY) = transformCoordinates(
//        posById = posById,
//        id1 = 1, x1 = 11L, y1 = 20L,
//        id2 = 2, x2 = 10L, y2 = 22L,
//        id3 = 3, x3 = 12L, y3 = 20L,
//        targetId = 7
//    )

    println("Parte 2 - Coordenadas luz 2026: $finalX,$finalY")
}

private fun addEdge(adj: MutableMap<Int, MutableSet<Int>>, u: Int, v: Int) {
    adj.getOrPut(u) { mutableSetOf() }.add(v)
    adj.getOrPut(v) { mutableSetOf() }.add(u)
}

/**
 * Reconstruye la cuadricula N x N usando los grados de los vertices:
 * - Grado 2: esquinas
 * - Grado 3: bordes (sin esquinas)
 * - Grado 4: interior
 */
private fun reconstructGrid(adj: Map<Int, Set<Int>>, n: Int): Array<IntArray> {
    val grid = Array(n) { IntArray(n) }
    val visited = mutableSetOf<Int>()

    if (n == 1) {
        grid[0][0] = adj.keys.first()
        return grid
    }

    // Paso 1: Anclar una esquina cualquiera (grado == 2) en (0, 0)
    val topLeft = adj.entries.firstOrNull { it.value.size == 2 }?.key
        ?: error("No se encontro ninguna esquina (grado 2).")

    grid[0][0] = topLeft
    visited.add(topLeft)

    // Paso 2: Recorrer la primera fila (r = 0) siguiendo el borde exterior (grado <= 3)
    val firstRight = adj.getValue(topLeft).first()
    grid[0][1] = firstRight
    visited.add(firstRight)

    for (c in 2 until n) {
        val prev = grid[0][c - 1]
        val nextInRow = adj.getValue(prev).firstOrNull { candidate ->
            candidate !in visited && adj.getValue(candidate).size <= 3
        } ?: error("No se pudo continuar el borde superior en columna $c.")

        grid[0][c] = nextInRow
        visited.add(nextInRow)
    }

    // Paso 3: Rellenar fila por fila hacia abajo (r = 1 .. n - 1).
    // Para (r - 1, c), el unico vecino no visitado es (r, c).
    for (r in 1 until n) {
        for (c in 0 until n) {
            val above = grid[r - 1][c]
            val below = adj.getValue(above).firstOrNull { it !in visited }
                ?: error("No se encontro vecino inferior no visitado para ($r, $c).")

            grid[r][c] = below
            visited.add(below)
        }
    }

    return grid
}

/**
 * Calcula la transformacion afin exacta desde 3 puntos no colineales y devuelve
 * las coordenadas (X, Y) transformadas de targetId.
 */
private fun transformCoordinates(
    posById: Map<Int, Coord>,
    id1: Int, x1: Long, y1: Long,
    id2: Int, x2: Long, y2: Long,
    id3: Int, x3: Long, y3: Long,
    targetId: Int
): Pair<Long, Long> {
    val p1 = posById[id1] ?: error("Falta el ID $id1 en la cuadricula.")
    val p2 = posById[id2] ?: error("Falta el ID $id2 en la cuadricula.")
    val p3 = posById[id3] ?: error("Falta el ID $id3 en la cuadricula.")
    val pTarget = posById[targetId] ?: error("Falta el ID $targetId en la cuadricula.")

    val dr2 = (p2.r - p1.r).toLong()
    val dc2 = (p2.c - p1.c).toLong()
    val dr3 = (p3.r - p1.r).toLong()
    val dc3 = (p3.c - p1.c).toLong()

    val dx2 = x2 - x1
    val dy2 = y2 - y1
    val dx3 = x3 - x1
    val dy3 = y3 - y1

    val det = dr2 * dc3 - dc2 * dr3
    check(det != 0L) { "Los tres puntos de referencia son colineales." }

    val numA = dx2 * dc3 - dx3 * dc2
    val numB = dr2 * dx3 - dr3 * dx2
    val numD = dy2 * dc3 - dy3 * dc2
    val numE = dr2 * dy3 - dr3 * dy2

    check(numA % det == 0L && numB % det == 0L && numD % det == 0L && numE % det == 0L) {
        "La transformacion no produce coeficientes enteros exactos."
    }

    val a = numA / det
    val b = numB / det
    val d = numD / det
    val e = numE / det

    val drTarget = (pTarget.r - p1.r).toLong()
    val dcTarget = (pTarget.c - p1.c).toLong()

    val finalX = x1 + a * drTarget + b * dcTarget
    val finalY = y1 + d * drTarget + e * dcTarget
    return finalX to finalY
}