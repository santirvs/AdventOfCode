package AoC2026;

import java.util.*

fun main() {
    val scan = Scanner(System.`in`)

    val waypoint = "roygbv".repeat(1000)
    val programOriginal = scan.nextLine();

    //Alterar el programa para colocar todas las r inicialmente, seguidas de todas las v, seguidas de las b, ....
    //Es decir, forzar a recorrer el patrón en orden inverso

    var program : String
    program = "r".repeat(contar(programOriginal, "r"))
    program += "v".repeat(contar(programOriginal, "v"))
    program += "b".repeat(contar(programOriginal, "b"))
    program += "g".repeat(contar(programOriginal, "g"))
    program += "y".repeat(contar(programOriginal, "y"))
    program += "o".repeat(contar(programOriginal, "o"))

    var index = 0
    var posWaypoint = 1
    while (index < program.length) {
        var c = program[index]

        while (c != waypoint[posWaypoint]) {
            posWaypoint++
        }
        posWaypoint++
        index++
    }

    println(posWaypoint-1)
}

fun contar(programOriginal: String, find: String): Int {
    var longitudOriginal = programOriginal.length
    var longitudFinal = programOriginal.replace(find,"").length

    return longitudOriginal - longitudFinal
}
