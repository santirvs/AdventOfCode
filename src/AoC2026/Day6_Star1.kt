package AoC2026;

import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import kotlin.math.sqrt


fun main(args: Array<String>) {
    val br = BufferedReader(InputStreamReader(System.`in`))


    // Grafo no dirigido: ID de luz -> Lista de IDs adyacentes
    val adj: MutableMap<Int?, MutableList<Int?>> = HashMap<Int?, MutableList<Int?>>()

    var line: String?
    while ((br.readLine().also { line = it }) != null) {
        line = line!!.trim { it <= ' ' }
        if (line.isEmpty()) {
            continue
        }


        // Formato esperado: "5-7,6,2"
        val parts: Array<String?> = line.split("-".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val u = parts[0]!!.trim { it <= ' ' }.toInt()

        val neighbors: Array<String?> =
            parts[1]!!.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        for (i in neighbors.indices) {
            val v = neighbors[i]!!.trim { it <= ' ' }.toInt()
            addEdge(adj, u, v)
        }
    }


    // 1. Calcular dimensiones de la cuadricula (N x N)
    val totalNodes = adj.size
    val n = Math.round(sqrt(totalNodes.toDouble())).toInt()

    check(n * n == totalNodes) { "El numero de nodos (" + totalNodes + ") no forma un cuadrado perfecto." }


    // 2. Reconstruir la cuadricula completa (preparado para Parte 2)
    val grid = reconstructGrid(adj, n)


    // 3. Parte 1: Obtener el elemento exactamente en el centro
    val mid = n / 2
    val centerLightId = grid[mid]!![mid]

    println("Dimension de la cuadricula: " + n + "x" + n)
    println("ID de la luz central (Parte 1): " + centerLightId)


    // --- ESPACIO PARA PARTE 2 ---
    // La matriz 'grid[r][c]' ya contiene los IDs ordenados espacialmente.
    // printGrid(grid);
}

/**
 * Anade una arista bidireccional evitando duplicados.
 */
private fun addEdge(adj: MutableMap<Int?, MutableList<Int?>>, u: Int, v: Int) {
    if (!adj.containsKey(u)) {
        adj.put(u, ArrayList<Int?>())
    }
    if (!adj.containsKey(v)) {
        adj.put(v, ArrayList<Int?>())
    }

    if (!adj.get(u)!!.contains(v)) {
        adj.get(u)!!.add(v)
    }
    if (!adj.get(v)!!.contains(u)) {
        adj.get(v)!!.add(u)
    }
}

/**
 * Reconstruye la matriz N x N respetando las adyacencias ortogonales.
 *
 * Estrategia topologica por grados de los vertices:
 * - Grado 2: Las 4 esquinas.
 * - Grado 3: Los bordes exteriores (sin contar esquinas).
 * - Grado 4: El interior de la cuadricula.
 *
 * Pasos:
 * 1. Elegir cualquier nodo de grado 2 como esquina superior izquierda (0, 0).
 * 2. Elegir uno de sus dos vecinos como (0, 1) y recorrer todo el borde superior
 * buscando siempre el unico vecino no visitado de grado <= 3 (borde o esquina).
 * 3. Rellenar las filas restantes (r = 1 .. N-1) de arriba hacia abajo:
 * cada celda (r, c) es el unico vecino no visitado de (r-1, c).
 */
private fun reconstructGrid(adj: MutableMap<Int?, MutableList<Int?>>, n: Int): Array<IntArray?> {
    val grid = Array<IntArray?>(n) { IntArray(n) }
    val visited: MutableSet<Int?> = HashSet<Int?>()


    // Caso trivial N = 1
    if (n == 1) {
        grid[0]!![0] = adj.keys.iterator().next()!!
        return grid
    }


    // Paso 1: Buscar una esquina cualquiera (grado == 2) para anclar (0, 0)
    var topLeft = -1
    for (entry in adj.entries) {
        if (entry.value.size == 2) {
            topLeft = entry.key!!
            break
        }
    }

    check(topLeft != -1) { "No se encontro ninguna esquina (grado 2)." }

    grid[0]!![0] = topLeft
    visited.add(topLeft)


    // Paso 2: Construir la primera fila (r = 0) siguiendo el borde superior.
    // De los dos vecinos de topLeft, elegimos el primero para ir hacia la derecha (0, 1).
    // (El otro quedara reservado automaticamente para (1, 0)).
    val firstRightNeighbor: Int = adj.get(topLeft)!!.get(0)!!
    grid[0]!![1] = firstRightNeighbor
    visited.add(firstRightNeighbor)

    for (c in 2..<n) {
        val prev = grid[0]!![c - 1]
        var nextInRow = -1

        val neighbors: MutableList<Int?> = adj.get(prev)!!
        for (i in neighbors.indices) {
            val candidate: Int = neighbors.get(i)!!
            // Debe ser un nodo no visitado y pertenecer al borde exterior (grado 2 o 3).
            // El vecino hacia abajo tendra grado 4 (o 3 si es la ultima columna, pero
            // en la ultima columna c == n-1 el unico vecino no visitado de grado <= 3 es la esquina).
            if (!visited.contains(candidate) && adj.get(candidate)!!.size <= 3) {
                nextInRow = candidate
                break
            }
        }

        grid[0]!![c] = nextInRow
        visited.add(nextInRow)
    }


    // Paso 3: Rellenar el resto de filas (r = 1 hasta n - 1).
    // Para cualquier celda (r-1, c) ya colocada:
    // - Si r-1 == 0, sus vecinos horizontales (0, c-1) y (0, c+1) ya estan en 'visited'.
    // - Si r-1 > 0, sus vecinos superior (r-2, c) y horizontales (r-1, c-1), (r-1, c+1) ya estan en 'visited'.
    // Por tanto, el UNICO vecino no visitado de (r-1, c) es necesariamente (r, c).
    for (r in 1..<n) {
        for (c in 0..<n) {
            val above = grid[r - 1]!![c]
            var below = -1

            val neighbors: MutableList<Int?> = adj.get(above)!!
            for (i in neighbors.indices) {
                val candidate: Int = neighbors.get(i)!!
                if (!visited.contains(candidate)) {
                    below = candidate
                    break
                }
            }

            grid[r]!![c] = below
            visited.add(below)
        }
    }

    return grid
}

/**
 * Metodo auxiliar para visualizar la cuadricula reconstruida.
 */
private fun printGrid(grid: Array<IntArray?>) {
    for (r in grid.indices) {
        val sb = StringBuilder()
        for (c in grid[r]!!.indices) {
            if (c > 0) {
                sb.append("\t")
            }
            sb.append(grid[r]!![c])
        }
        println(sb.toString())
    }
}
