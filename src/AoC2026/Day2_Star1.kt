package AoC2026;

import java.util.*

// Leer el waypoint
// Leer el programa
// Movernos por el waypoint según el programa
// Mostrar la posición final

fun main() {
    val scan = Scanner(System.`in`)

    val waypoint = "roygbv".repeat(1000)
    val program = scan.nextLine();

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
