package AoC2026;

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Scanner
import kotlin.math.roundToInt
import kotlin.math.sqrt


fun main() {
    val sc: Scanner = Scanner(System.`in`)

    //Leer los datos
    val semilla = sc.nextLine().split(":")[1].trim()
    val start = sc.nextLine().split(":")[1].trim().toInt()
    val lenght = sc.nextLine().split(":")[1].trim().toInt()

    var password = semilla
    var step = 0
    while (password.length < (start+lenght)) {
        password += password.substring(step, step+step+1).reversed()
        step++
    }

    println(password.substring(start-1, start+lenght-1))


}
