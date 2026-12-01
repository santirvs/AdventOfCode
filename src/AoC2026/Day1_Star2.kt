package AoC2026;

import java.lang.Integer.MAX_VALUE
import java.util.*

// Leer las entradas
// Buscar las 3 más repetidas
// Multiplicarlas entre ellas

fun main() {
    val scan = Scanner(System.`in`)

    var freq = MutableList<Int>(1000)  { 0 }

    while (scan.hasNextInt()) {
        val num = scan.nextInt()
        freq.set(num, freq.get(num)+1)

        println("Ha llegado $num y ya tengo ${freq.get(num)}")
    }

    //Buscar las 3 posiciones con menos frecuencia
    var max1 = Integer.MAX_VALUE
    var max2 = Integer.MAX_VALUE
    var max3 = Integer.MAX_VALUE
    var index1 = 0
    var index2 = 0
    var index3 = 0

    for (i in 0..999) {
        var valor = freq.get(i)
        if (valor>0 && valor <= max1) {
            index3 = index2
            max3 = max2
            index2 = index1
            max2 = max1
            index1 = i
            max1 = valor
        } else if (valor >0 && valor <= max2) {
            index3 = index2
            max3 = max2
            index2 = i
            max2 = valor
        } else if (valor>0 && valor <= max3){
            index3 = i
            max3 = valor
        }
    }


    println("Los máximos son: $index1 - $index2 - $index3")

    println("La multiplicación es: ${index1 * index2 * index3}")

}
