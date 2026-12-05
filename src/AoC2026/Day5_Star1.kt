package AoC2026;

import java.util.LinkedList
import java.util.Scanner

data class Opcion (
    var valor: Int,
    var profundidad : Int
)

fun main() {

    val sc : Scanner = Scanner(System.`in`)

    val numeros: HashSet<Int> = HashSet()
    val lista: LinkedList<Opcion> = LinkedList()

    val operaciones = ArrayList<String>()

    //Leer las operaciones disponibles
    while (sc.hasNext()) {
        var operacion = sc.next()
        operaciones.add(operacion)
    }

    lista.add(Opcion(0,0))
    while (!lista.isEmpty()) {
        var numero = lista.pollFirst()
        if (!numeros.contains(numero.valor) && numero.profundidad <= 3) {
            numeros.add(numero.valor)
            if (numero.profundidad < 3) {
                for (operacion in operaciones) {
                    var resultado = aplicarOperacion(operacion, numero.valor)
                    lista.add(Opcion(resultado, numero.profundidad + 1))
                }
            }

        }
    }

    //Sumar la lista de números
    var suma : Long = 0
    for (numero in numeros) {
        println("Número a sumar: $numero")
        suma += numero
    }

    println(suma)

}

fun aplicarOperacion(
    operacion: String,
    numero: Int
) : Int {
    var resultado : Int

    if  (operacion == "[bksp]")  resultado = numero / 10;
    else if (operacion == "[oct]") resultado = Integer.parseInt(Integer.toOctalString(numero))
    else if (operacion.contains("->")) {
        var origen = operacion.substring(1, operacion.indexOf('-'))
        var destino = operacion.substring(operacion.indexOf('>')+1, operacion.length-1)
        resultado = Integer.parseInt(numero.toString().replace(origen, destino))
    } else if (operacion[1] == '/')  {
        var divisor = Integer.parseInt(operacion.substring(2, operacion.length-1))
        resultado = numero / divisor
    } else if (operacion[1] == '*') {
        var multiplicador = Integer.parseInt(operacion.substring(2, operacion.length-1))
        resultado = numero * multiplicador
    } else {
        var sValor = operacion.substring(1, operacion.length-1)
        var valor = Integer.parseInt( sValor)
        resultado = numero*10 + valor
    }

    return resultado;
}
