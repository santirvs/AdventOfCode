package AoC2026;

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Scanner
import kotlin.math.roundToInt
import kotlin.math.sqrt

import java.io.File
import kotlin.math.sqrt

// Para una letra en el índice i, encuentra de qué paso proviene
fun getStepNumber(i: Long, seedLen: Int): Long {
    val j = i - seedLen
    return ((-1.0 + sqrt((1L + 8L * j).toDouble())) / 2.0).toLong()
}

// Para una letra en el índice i, encuentra de qué índice anterior fue copiada
fun getPrev(i: Long, seedLen: Int): Long {
    val step = getStepNumber(i, seedLen)
    val j = i - seedLen
    val offset = j - (step * (step + 1L)) / 2L
    return step + step - offset
}

fun main() {
    val sc: Scanner = Scanner(System.`in`)

    //Leer los datos
    val semilla = sc.nextLine().split(":")[1].trim()
    val start = sc.nextLine().split(":")[1].trim().toLong() + 100_000_000_000_000L
    val lenght = sc.nextLine().split(":")[1].trim().toLong()

    val password = StringBuilder()

    for (startIdx in (start - 1L) until (start + lenght - 1L)) {
        var i = startIdx
        while (i > semilla.length - 1) {
            i = getPrev(i, semilla.length)
        }
        password.append(semilla[i.toInt()])
    }

    println(password.toString())
}