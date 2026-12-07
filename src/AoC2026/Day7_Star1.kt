package AoC2026;

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Scanner
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class Position(
    val nombre : String,
    var x: Int?,
    var y: Int?,
    val relativos : ArrayList<String>
)

var mapa:HashMap<String, Position> = HashMap()

fun main() {
    val sc : Scanner = Scanner(System.`in`)

    //Leer los datos
    while (sc.hasNext()) {
        val linea = sc.nextLine().split(" is ")

        var nombre = linea[0]
        var relativo = linea[1]

        if (mapa.containsKey(nombre)) {
            val p = mapa.get(nombre)
            p!!.relativos.add(relativo)
        } else {
            mapa.put(nombre, Position(nombre, null, null, arrayListOf(relativo)))
        }
    }

    /*
    //Mostrar si hay alguna posición con más de 1 definición

    for (nombre in mapa.keys) {
        if (mapa.get(nombre)!!.relativos.size > 1) {
            println("La entrada $nombre tiene ${mapa.get(nombre)!!.relativos.size} definiciones")
        }
    }
    */

    //Resolver el puzzle
    solve("SHOVEL")

    println("SHOWEL se encuentra en ${mapa.get("SHOVEL")}")

}

fun solve(string: String) {
    val p : Position? = mapa.get(string)

    if (p == null) return;  // No existe esa referencia

    if (p.x != null && p.y != null) return;  // Ya está resuelto

    for (s : String in p.relativos) {
        //Analizar s
        if (s.startsWith("at") ) {
            val coordenadas = s.substring(3).split(",")
            p.x =  coordenadas[0].toIntOrNull()
            p.y = coordenadas[1].toIntOrNull()
        } else if (s.contains("from")) {
            val relativo = s.split(" from ")
            val punto : String = relativo[1]
            solve(punto)
            val desplazamiento = relativo[0].split(",")
            val pRel = mapa.get(punto)
            if (pRel == null || pRel.x == null || pRel.y == null) continue;

            p.x = pRel.x!! + desplazamiento[0].toInt()
            p.y = pRel.y!! + desplazamiento[1].toInt()
        } else if (s.startsWith("between")) {
            val relativos = s.substring(8).split(" and ")
            solve(relativos[0])
            solve(relativos[1])
            val pRel1 = mapa.get(relativos[0])
            val pRel2 = mapa.get(relativos[1])

            if (pRel1 == null || pRel2 == null || pRel1.x == null || pRel2.x == null) continue;

            p.x = pRel1.x!! + ((pRel2.x!! - pRel1.x!!) / 2)
            p.y = pRel1.y!! + ((pRel2.y!! - pRel1.y!!) / 2)
        }
    }

}
