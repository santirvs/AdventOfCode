package AoC2026
import java.io.File

fun forward(acc: Long, rawInst: String): Long {
    val parts = rawInst.split("=", limit = 2)
    require(parts.size == 2) { "Instrucción inválida: $rawInst" }

    var inst = parts[1].trim()
    val cond: Boolean = if (" if " in inst) {
        val ifParts = inst.split(" if ", limit = 2)
        inst = ifParts[0].trim()
        val condStr = ifParts[1].trim()

        when {
            " < " in condStr -> {
                val target = condStr.split(" < ", limit = 2)[1].trim().toLong()
                acc < target
            }
            " > " in condStr -> {
                val target = condStr.split(" > ", limit = 2)[1].trim().toLong()
                acc > target
            }
            else -> throw IllegalArgumentException("Condición inválida: $condStr")
        }
    } else {
        true
    }

    var nextAcc = acc
    if (cond) {
        nextAcc = when {
            " + " in inst -> {
                val target = inst.split(" + ", limit = 2)[1].trim().toLong()
                nextAcc + target
            }
            " - " in inst -> {
                val target = inst.split(" - ", limit = 2)[0].trim().toLong()
                target - nextAcc
            }
            else -> throw IllegalArgumentException("Operación inválida: $inst")
        }
    }

    return nextAcc
}

fun main() {
    val instrs = File("./src/AoC2026/Samples/Day11_sample2.txt").readText().trim().lines()

    var acc = 2026L
    for (inst in instrs) {
        acc = forward(acc, inst)
    }

    val answer = acc
    println(answer)
}