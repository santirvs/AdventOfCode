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
fun minInstructions(barcode: String): Int {
    val n = barcode.length

    // Probamos longitudes de secuencia `k` de menor a mayor: el primer `k` válido es el mínimo.
    for (k in 1..n) {
        var isValidPeriod = true

        // Revisamos cada clase de congruencia módulo `k` (cada posición dentro del patrón de tamaño `k`).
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

/**
 * Calcula el total de instrucciones necesarias para reimprimir una lista de códigos de barras.
 * Como la memoria de la impresora se limpia tras cada impresión, cada código se resuelve
 * de forma independiente y sus mínimos se suman.
 */
fun totalInstructions(barcodes: List<String>): Int {
    return barcodes.sumOf { minInstructions(it) }
}

fun main() {
    val exampleBarcodes : MutableList<String> = mutableListOf()
    val scan : Scanner = Scanner(System.`in`)

    while (scan.hasNext()) {
        exampleBarcodes.add (scan.nextLine())
    }


    exampleBarcodes.forEach { barcode ->
        println("$barcode -> ${minInstructions(barcode)}")
    }

    val total = totalInstructions(exampleBarcodes)
    println("Total de instrucciones: $total")
}