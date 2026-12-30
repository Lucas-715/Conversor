package dev.calculadora

enum class Operacao(val simbolo: String) {
    SOMA("+"), SUBTRACAO("−"), MULTIPLICACAO("×"), DIVISAO("÷")
}

fun calcular(primeiro: String, segundo: String, operacao: Operacao): String {
    fun numero(texto: String) = texto.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
    val a = numero(primeiro) ?: return "Confira o primeiro número"
    val b = numero(segundo) ?: return "Confira o segundo número"
    val valor = when (operacao) {
        Operacao.SOMA -> a + b
        Operacao.SUBTRACAO -> a - b
        Operacao.MULTIPLICACAO -> a * b
        Operacao.DIVISAO -> if (b == 0.0) return "Divisão por zero" else a / b
    }
    if (!valor.isFinite()) return "Fora do intervalo"
    return if (valor == 0.0) "0" else valor.toString().removeSuffix(".0").replace('.', ',')
}
