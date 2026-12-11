package AoC2026
import java.io.File
import kotlin.math.max
import kotlin.math.min

data class RangeLong(val start: Long, val end: Long)

fun backwardRange(range: RangeLong, rawInst: String): Set<RangeLong> {
    var start = range.start
    var end = range.end
    var inst = rawInst.split("=", limit = 2)[1].trim()

    if ("if" !in inst) {
        when {
            " + " in inst -> {
                val target = inst.split(" + ", limit = 2)[1].trim().toLong()
                start -= target
                end -= target
            }
            " - " in inst -> {
                val target = inst.split(" - ", limit = 2)[0].trim().toLong()
                val newStart = target - end
                val newEnd = target - start
                start = newStart
                end = newEnd
            }
            else -> throw IllegalArgumentException("Operación inválida: $inst")
        }

        return setOf(RangeLong(start, end))
    } else {
        val output = mutableSetOf<RangeLong>()
        val ifParts = inst.split(" if ", limit = 2)
        inst = ifParts[0].trim()
        val cond = ifParts[1].trim()

        var startOther: Long
        var endOther: Long

        when {
            " + " in inst -> {
                val target = inst.split(" + ", limit = 2)[1].trim().toLong()
                startOther = start - target
                endOther = end - target
            }
            " - " in inst -> {
                val target = inst.split(" - ", limit = 2)[0].trim().toLong()
                startOther = target - end
                endOther = target - start
            }
            else -> throw IllegalArgumentException("Operación inválida: $inst")
        }

        when {
            " < " in cond -> {
                val condTarget = cond.split(" < ", limit = 2)[1].trim().toLong()
                start = max(condTarget, start)
                endOther = min(condTarget - 1L, endOther)
            }
            " > " in cond -> {
                val condTarget = cond.split(" > ", limit = 2)[1].trim().toLong()
                end = min(condTarget, end)
                startOther = max(condTarget + 1L, startOther)
            }
            else -> throw IllegalArgumentException("Condición inválida: $cond")
        }

        if (start <= end) {
            output.add(RangeLong(start, end))
        }
        if (startOther <= endOther) {
            output.add(RangeLong(startOther, endOther))
        }
        return output
    }
}

fun backwardMultiple(ranges: List<RangeLong>, inst: String): List<RangeLong> {
    val sorted = ranges
        .flatMap { backwardRange(it, inst) }
        .distinct()
        .sortedWith(compareBy<RangeLong> { it.start }.thenBy { it.end })
        .toMutableList()

    if (sorted.isEmpty()) return emptyList()

    val first = sorted.removeAt(0)
    val output = mutableListOf(mutableListOf(first.start, first.end))

    for (r in sorted) {
        val last = output.last()
        if (r.start <= last[1] + 1L) {
            last[1] = max(last[1], r.end)
        } else {
            output.add(mutableListOf(r.start, r.end))
        }
    }

    return output.map { RangeLong(it[0], it[1]) }
}

fun main() {
    val instrs = File("./src/AoC2026/Samples/Day11_sample2.txt").readText().trim().lines()

    var ranges = listOf(RangeLong(2026L, 2026L))
    for (inst in instrs.asReversed()) {
        ranges = backwardMultiple(ranges, inst)
    }

    val answer: Long = ranges.sumOf { it.end - it.start + 1L }
    println(answer)
}