import dev.calculadora.Operacao
import dev.calculadora.calcular
import kotlin.test.Test
import kotlin.test.assertEquals

class CalculadoraTest {
    @Test fun operations() {
        assertEquals("3,5", calcular("1,5", "2", Operacao.SOMA))
        assertEquals("-2", calcular("1", "3", Operacao.SUBTRACAO))
        assertEquals("15", calcular("5", "3", Operacao.MULTIPLICACAO))
        assertEquals("4", calcular("12", "3", Operacao.DIVISAO))
    }

    @Test fun invalidInputs() {
        assertEquals("Divisão por zero", calcular("3", "0", Operacao.DIVISAO))
        assertEquals("Confira o primeiro número", calcular("inf", "2", Operacao.SOMA))
        assertEquals("Confira o segundo número", calcular("3", "", Operacao.SOMA))
    }
}
