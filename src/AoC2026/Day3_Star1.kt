package AoC2026;
import java.util.Scanner

fun contarCuadrados(grid: List<String>): Long {
    val filas = grid.size
    if (filas == 0) return 0L
    val cols = grid[0].length

    var count = 0L

    for (fila in 0 until filas) {
        val rowStr = grid[fila]
        for (columna in 0 until cols) {
            // Poda: si no hay árbol en la esquina superior izquierda, no puede iniciar un cuadrado
            if (rowStr[columna] != '#') continue

            // Distancia máxima entre esquinas (lado = d + 1 celdas)
            val maxD = minOf(filas - 1 - fila, cols - 1 - columna)
            for (delta in 1..maxD) {
                if (grid[fila][columna + delta] == '#' &&
                    grid[fila + delta][columna] == '#' &&
                    grid[fila + delta][columna + delta] == '#'
                ) {
                    count++
                }
            }
        }
    }

    return count
}

fun main() {
    val scan = Scanner(System.`in`)
    val grid = mutableListOf<String>()


    while (scan.hasNext()) {
        var line = scan.nextLine()
        val trimmed = line.trim()
        if (trimmed.isNotEmpty()) {
            grid.add(trimmed)
        }
    }

    var result = contarCuadrados(grid)

    println(result)
}