package AoC2026;

//Copiado de reddit.
//No tenía claro qué me estaban pidiendo. No había X, no encontraba una X dibujada...
//Parece que al final lo que pide es la X (sí que había, pero no como elemento directo sino como relativo)
// y había que inferir su valor a partir de los conocidos
// Lo hace construyendo un sistema de ecuaciones lineales y resolviendolo mediante Gauss-Jordan (??? IA dixit)

// IDEA para probar: Al tratar una posición relativa, crear también la regla inversa y
// hacer una segunda o varias pasadas hasta tener todas las posiciones definidas


import java.io.File
import java.math.BigInteger

object SolverD07 {
    private data class PairLong(val first: Long, val second: Long)

    private sealed interface Rule {
        data class At(val node: String, val x: Long, val y: Long) : Rule
        data class Between(val node: String, val startNode: String, val endNode: String) : Rule
        data class From(val node: String, val dx: Long, val dy: Long, val fromNode: String) : Rule
    }

    private fun parseRules(path: String): List<Rule> {
        val rules = mutableListOf<Rule>()
        for (raw in File(path).readLines()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val parts = line.split(" ")

            when {
                "is at" in line -> {
                    val node = parts[0]
                    val coords = parts.last().split(",")
                    require(coords.size == 2) { "Coordenadas inválidas en: $line" }
                    rules += Rule.At(node, coords[0].trim().toLong(), coords[1].trim().toLong())
                }
                "between" in line -> {
                    val node = parts[0]
                    val bS = parts[parts.size - 3]
                    val bE = parts.last()
                    require(parts[parts.size - 2] == "and") { "Se esperaba 'and' en: $line" }
                    rules += Rule.Between(node, bS, bE)
                }
                "from" in line && "is" in line -> {
                    val node = parts[0]
                    require(parts[parts.size - 2] == "from") { "Se esperaba 'from' en: $line" }
                    val delta = parts[parts.size - 3].split(",")
                    require(delta.size == 2) { "Desplazamiento inválido en: $line" }
                    rules += Rule.From(node, delta[0].trim().toLong(), delta[1].trim().toLong(), parts.last())
                }
                else -> error("Línea no reconocida: $line")
            }
        }
        return rules
    }

    fun mainPt1(path: String) {
        val rules = parseRules(path)
        val resolvers = mutableMapOf<String, (MutableSet<String>) -> PairLong>()

        for (rule in rules) {
            when (rule) {
                is Rule.At -> {
                    resolvers[rule.node] = { _ -> PairLong(rule.x, rule.y) }
                }
                is Rule.Between -> {
                    resolvers[rule.node] = { seen ->
                        val s = resolvers.getValue(rule.startNode)(seen)
                        val e = resolvers.getValue(rule.endNode)(seen)
                        PairLong(
                            Math.floorDiv(s.first + e.first, 2L),
                            Math.floorDiv(s.second + e.second, 2L)
                        )
                    }
                }
                is Rule.From -> {
                    resolvers[rule.node] = { seen ->
                        val base = resolvers.getValue(rule.fromNode)(seen)
                        PairLong(base.first + rule.dx, base.second + rule.dy)
                    }
                }
            }
        }

        val shovelResolver = resolvers["SHOVEL"] ?: error("No existe regla para SHOVEL")
        val ans = shovelResolver(mutableSetOf())
        println("(${ans.first}, ${ans.second})")
    }

    // Racional exacto para evitar redondeos intermedios (equivalente a z3.Real)
    private class Rat(num: BigInteger, den: BigInteger = BigInteger.ONE) : Comparable<Rat> {
        val num: BigInteger
        val den: BigInteger

        init {
            require(den != BigInteger.ZERO) { "Denominador cero" }
            val g = num.gcd(den)
            val sign = if (den.signum() < 0) -BigInteger.ONE else BigInteger.ONE
            this.num = (num / g) * sign
            this.den = (den / g) * sign
        }

        constructor(v: Long) : this(BigInteger.valueOf(v), BigInteger.ONE)

        fun isZero(): Boolean = num.signum() == 0

        operator fun plus(o: Rat) = Rat(num * o.den + o.num * den, den * o.den)
        operator fun minus(o: Rat) = Rat(num * o.den - o.num * den, den * o.den)
        operator fun times(o: Rat) = Rat(num * o.num, den * o.den)
        operator fun div(o: Rat): Rat {
            require(!o.isZero()) { "División por cero" }
            return Rat(num * o.den, den * o.num)
        }

        override fun compareTo(other: Rat): Int = (this.num * other.den).compareTo(other.num * this.den)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Rat) return false
            return num == other.num && den == other.den
        }

        override fun hashCode(): Int = 31 * num.hashCode() + den.hashCode()

        override fun toString(): String = if (den == BigInteger.ONE) num.toString() else "$num/$den"
    }

    // Resuelve A * x = b para una variable (x o y) usando Gauss-Jordan sobre racionales exactos
    private fun solveSystem(rules: List<Rule>, coordSelector: (Rule) -> Triple<Rat, Rat, Rat>): Map<String, Rat> {
        val varIndex = LinkedHashMap<String, Int>()
        fun idxOf(name: String): Int = varIndex.getOrPut(name) { varIndex.size }

        for (rule in rules) {
            when (rule) {
                is Rule.At -> idxOf(rule.node)
                is Rule.Between -> {
                    idxOf(rule.node)
                    idxOf(rule.startNode)
                    idxOf(rule.endNode)
                }
                is Rule.From -> {
                    idxOf(rule.node)
                    idxOf(rule.fromNode)
                }
            }
        }

        val numVars = varIndex.size
        val rows = mutableListOf<Array<Rat>>()
        val half = Rat(BigInteger.ONE, BigInteger.TWO)

        for (rule in rules) {
            val row = Array(numVars + 1) { Rat(0L) }
            val (atVal, deltaVal, _) = coordSelector(rule)

            when (rule) {
                is Rule.At -> {
                    // node = atVal
                    row[idxOf(rule.node)] = Rat(1L)
                    row[numVars] = atVal
                }
                is Rule.Between -> {
                    // node - 0.5*startNode - 0.5*endNode = 0
                    row[idxOf(rule.node)] = Rat(1L)
                    row[idxOf(rule.startNode)] = row[idxOf(rule.startNode)] - half
                    row[idxOf(rule.endNode)] = row[idxOf(rule.endNode)] - half
                    row[numVars] = Rat(0L)
                }
                is Rule.From -> {
                    // node - fromNode = deltaVal
                    row[idxOf(rule.node)] = Rat(1L)
                    row[idxOf(rule.fromNode)] = row[idxOf(rule.fromNode)] - Rat(1L)
                    row[numVars] = deltaVal
                }
            }
            rows += row
        }

        val m = rows.size
        var pivotRow = 0

        for (col in 0 until numVars) {
            if (pivotRow >= m) break

            var sel = -1
            for (r in pivotRow until m) {
                if (!rows[r][col].isZero()) {
                    sel = r
                    break
                }
            }
            if (sel == -1) continue

            if (sel != pivotRow) {
                val tmp = rows[pivotRow]
                rows[pivotRow] = rows[sel]
                rows[sel] = tmp
            }

            val pivotVal = rows[pivotRow][col]
            for (c in col..numVars) {
                rows[pivotRow][c] = rows[pivotRow][c] / pivotVal
            }

            for (r in 0 until m) {
                if (r != pivotRow && !rows[r][col].isZero()) {
                    val factor = rows[r][col]
                    for (c in col..numVars) {
                        rows[r][c] = rows[r][c] - factor * rows[pivotRow][c]
                    }
                }
            }

            pivotRow++
        }

        // Verifica inconsistencias (0 = c con c != 0)
        for (r in pivotRow until m) {
            var allZero = true
            for (c in 0 until numVars) {
                if (!rows[r][c].isZero()) {
                    allZero = false
                    break
                }
            }
            require(!(allZero && !rows[r][numVars].isZero())) { "Sistema incompatible (UNSAT)" }
        }

        // Extrae variables con pivote único en su columna
        val solution = mutableMapOf<String, Rat>()
        for ((name, col) in varIndex) {
            var nonZeroRow = -1
            var count = 0
            for (r in 0 until m) {
                if (!rows[r][col].isZero()) {
                    nonZeroRow = r
                    count++
                }
            }
            if (count == 1 && nonZeroRow != -1) {
                var onlyThisVar = true
                for (c in 0 until numVars) {
                    if (c != col && !rows[nonZeroRow][c].isZero()) {
                        onlyThisVar = false
                        break
                    }
                }
                if (onlyThisVar) {
                    solution[name] = rows[nonZeroRow][numVars] / rows[nonZeroRow][col]
                }
            }
        }

        return solution
    }

    fun mainPt2(path: String) {
        val rules = parseRules(path)

        val solX = solveSystem(rules) { rule ->
            when (rule) {
                is Rule.At -> Triple(Rat(rule.x), Rat(0L), Rat(0L))
                is Rule.From -> Triple(Rat(0L), Rat(rule.dx), Rat(0L))
                is Rule.Between -> Triple(Rat(0L), Rat(0L), Rat(0L))
            }
        }

        val solY = solveSystem(rules) { rule ->
            when (rule) {
                is Rule.At -> Triple(Rat(rule.y), Rat(0L), Rat(0L))
                is Rule.From -> Triple(Rat(0L), Rat(rule.dy), Rat(0L))
                is Rule.Between -> Triple(Rat(0L), Rat(0L), Rat(0L))
            }
        }

        val xVal = solX["X"] ?: error("No se pudo determinar X_x")
        val yVal = solY["X"] ?: error("No se pudo determinar X_y")
        println("$xVal,$yVal")
    }
}

fun main() {

    val path = "./src/Aoc2026/Day7_input.txt"
    SolverD07.mainPt1(path)
    SolverD07.mainPt2(path)
}