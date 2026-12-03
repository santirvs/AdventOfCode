package AoC2026;
import java.util.Scanner

fun contarCuadradosRotados(grid: List<String>): Long {
    val filas = grid.size
    if (filas == 0) return 0L
    val cols = grid[0].length

    var count = 0L

    for (fila in 0 until filas) {
        val filaIni = grid[fila]
        for (columna in 0 until cols) {
            if (filaIni[columna] != '#') continue

            // P3 = (fila + dc, columna - dr) exige columna - dr >= 0  =>  dr <= columna
            // P2 = (fila + dr + dc, columna + dc - dr) exige fila + dr + dc < rows
            val maxDeltaFila = minOf(filas - 1 - fila, columna)

            for (deltaFila in 0..maxDeltaFila) {
                // dc >= 1 garantiza que no contemos cuadrados duplicados por rotación
                val maxDeltaColumna = minOf(cols - 1 - columna, filas - 1 - fila - deltaFila)

                for (deltaColumna in 1..maxDeltaColumna) {
                    if (grid[fila + deltaFila][columna + deltaColumna] == '#' &&           // P1
                        grid[fila + deltaColumna][columna - deltaFila] == '#' &&           // P3
                        grid[fila + deltaFila + deltaColumna][columna + deltaColumna - deltaFila] == '#'    // P2
                    ) {
                        count++
                    }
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

    var result = contarCuadradosRotados(grid)

    println(result)
}