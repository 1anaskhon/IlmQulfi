package uz.vazifa.app

import kotlin.random.Random

data class Task(val text: String, val answer: Int)

object MathGen {
    fun next(level: Int): Task = when (level) {
        1 -> if (Random.nextBoolean()) {
            val a = Random.nextInt(5, 50); val b = Random.nextInt(5, 50)
            Task("$a + $b", a + b)
        } else {
            val a = Random.nextInt(20, 99); val b = Random.nextInt(5, a)
            Task("$a - $b", a - b)
        }
        2 -> if (Random.nextBoolean()) {
            val a = Random.nextInt(3, 13); val b = Random.nextInt(3, 13)
            Task("$a × $b", a * b)
        } else {
            val a = Random.nextInt(100, 500); val b = Random.nextInt(20, 300)
            Task("$a + $b", a + b)
        }
        else -> when (Random.nextInt(3)) {
            0 -> { val a = Random.nextInt(3, 13); val b = Random.nextInt(3, 13); val c = Random.nextInt(1, 40)
                Task("$a × $b + $c", a * b + c) }
            1 -> { val a = Random.nextInt(2, 20); val b = Random.nextInt(2, 20); val c = Random.nextInt(2, 9)
                Task("($a + $b) × $c", (a + b) * c) }
            else -> { val a = Random.nextInt(6, 15); val b = Random.nextInt(6, 15); val c = Random.nextInt(1, a * b)
                Task("$a × $b - $c", a * b - c) }
        }
    }
}
