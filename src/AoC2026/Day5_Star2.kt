package AoC2026;

import java.util.LinkedList
import java.util.Scanner

data class Opcion2 (
    var valor: Int,
    var profundidad : Int
)

fun main() {

    val sc : Scanner = Scanner(System.`in`)

    val numeros: HashSet<Int> = HashSet()
    val lista: LinkedList<Opcion2> = LinkedList()

    val operaciones = ArrayList<String>()

    //Leer las operaciones disponibles
    while (sc.hasNext()) {
        var operacion = sc.next()
        operaciones.add(operacion)
    }

    lista.add(Opcion2(0,0))
    while (!lista.isEmpty()) {
        var numero = lista.pollFirst()
        if (!numeros.contains(numero.valor)) {
            numeros.add(numero.valor)
            for (operacion in operaciones) {
                var resultado = aplicarOperacion2(operacion, numero.valor)
                lista.add(Opcion2(resultado, numero.profundidad + 1))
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

fun aplicarOperacion2(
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

    if (resultado > 9999) return numero;
    else return resultado;
}
