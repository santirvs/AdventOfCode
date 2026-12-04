package AoC2026;

import java.util.Scanner

/**
 * Calcula el número mínimo de instrucciones necesarias para reimprimir un único código de barras.
 *
 * Planteamiento:
 * Si enviamos una secuencia de longitud `k` (1 <= k <= n), la impresora repetirá esa secuencia
 * de forma cíclica, por lo que el carácter generado en el índice `i` dependerá únicamente de `i % k`.
 * Los caracteres '?' actúan como comodines y pueden tomar cualquier color.
 * Por lo tanto, `k` es una longitud de instrucción válida si y solo si, para cada resto `r`
 * entre `0` y `k - 1`, todos los caracteres conocidos (distintos de '?') en las posiciones
 * `i = r, r + k, r + 2k, ...` coinciden entre sí.
 */
fun minInstructions2(barcode: String): Int {
    val n = barcode.length

    // Probamos longitudes de secuencia `k` de menor a mayor: el primer `k` válido es el mínimo.
    for (k in 1..n) {
        var isValidPeriod = true

        // Revisamos que cada posición dentro del patrón de tamaño `k` coincida con el patrón (revisar todos los módulos).
        for (r in 0 until k) {
            var expectedColor: Char? = null
            var i = r

            // Recorremos todos los índices de la cadena que caen en la misma posición `r` del patrón.
            while (i < n) {
                val current = barcode[i]
                if (current != '?') {
                    if (expectedColor == null) {
                        // Fijamos el color requerido para esta posición del patrón.
                        expectedColor = current
                    } else if (expectedColor != current) {
                        // Conflicto: dos posiciones separadas por múltiplos de `k` exigen colores distintos.
                        isValidPeriod = false
                        break
                    }
                }
                i += k
            }

            if (!isValidPeriod) {
                break
            }
        }

        if (isValidPeriod) {
            return k
        }
    }

    // En el peor caso, la propia longitud completa de la cadena es válida.
    return n
}

fun main() {
    val exampleBarcodes : MutableList<String> = mutableListOf()
    val exampleBarcodes2 : MutableList<String> = mutableListOf()
    val scan : Scanner = Scanner(System.`in`)

    while (scan.hasNext()) {
        exampleBarcodes.add (scan.nextLine())
    }

    //Eliminar saltos de línea
    val sb : StringBuilder = StringBuilder()
    for (st in exampleBarcodes) {
        sb.append(st)
    }

    val total = minInstructions2(sb.toString())
    println("Total de instrucciones: $total")
}