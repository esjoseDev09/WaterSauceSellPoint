package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DineroTest {

    @Test
    @DisplayName("Dos montos equivalentes deben ser iguales y tener el mismo hashCode")
    void pruebaDeDineroMontosEquivalentesSonIguales() {
        assertEquals(Dinero.de("50"), Dinero.de("50.00"));
        assertEquals(Dinero.de("50").hashCode(), Dinero.de("50.00").hashCode());
    }

    @Test
    @DisplayName("Debe redondear al centavo más cercano usando HALF_UP")
    void pruebaDeDineroRedondeaAlCentavoHalfUp() {
        assertEquals(Dinero.de("10.01"), Dinero.de("10.005"));
    }

    @Test
    @DisplayName("Debe sumar y restar montos correctamente")
    void pruebaDeDineroSumaYResta() {
        assertEquals(Dinero.de("130"), Dinero.de("100").sumar(Dinero.de("30")));
        assertEquals(Dinero.de("70"), Dinero.de("200").restar(Dinero.de("130")));
    }

    @Test
    @DisplayName("Debe multiplicar el monto por una cantidad")
    void pruebaDeDineroMultiplicaPorCantidad() {
        assertEquals(Dinero.de("150"), Dinero.de("50").por(3));
    }

    @Test
    @DisplayName("Multiplicar por cantidad negativa debe lanzar excepción")
    void pruebaDeDineroMultiplicarPorCantidadNegativaLanzaExcepcion() {
        assertThrows(ValidacionException.class, () -> Dinero.de("50").por(-1));
    }

    @Test
    @DisplayName("Debe comparar montos correctamente")
    void pruebaDeDineroComparaMontos() {
        assertTrue(Dinero.de("200").esMayorOIgualQue(Dinero.de("200")));
        assertTrue(Dinero.de("10").esMenorQue(Dinero.de("10.01")));
        assertFalse(Dinero.de("10").esMenorQue(Dinero.de("10.00")));
    }

    @Test
    @DisplayName("Dinero.CERO no debe ser positivo")
    void pruebaDeDineroCeroNoEsPositivo() {
        assertFalse(Dinero.CERO.esPositivo());
        assertTrue(Dinero.de("0.01").esPositivo());
    }

    @Test
    @DisplayName("toString() debe mostrar exactamente dos decimales")
    void pruebaDeDineroToStringMuestraDosDecimales() {
        assertEquals("$50.00", Dinero.de("50").toString());
        assertEquals("$50.50", Dinero.de("50.5").toString());
        assertEquals("$0.01", Dinero.de("0.01").toString());
    }

    @Test
    @DisplayName("Debe exponer el valor como BigDecimal solo para persistencia")
    void pruebaDeDineroExponeElValorSoloComoBigDecimalParaPersistencia() {
        assertEquals("50.00", Dinero.de("50").valor().toPlainString());
        assertEquals("50.50", Dinero.de("50.5").valor().toPlainString());
    }

    @Test
    @DisplayName("Debe rechazar valores nulos en de()")
    void pruebaDeDineroRechazaNulos() {
        assertThrows(ValidacionException.class, () -> Dinero.de((String) null));
        assertThrows(ValidacionException.class, () -> Dinero.de((java.math.BigDecimal) null));
    }

    @Test
    @DisplayName("Restar no puede dar un resultado negativo, pero sí cero")
    void pruebaDeDineroRestarNoPermiteResultadoNegativo() {
        assertThrows(ValidacionException.class,
                () -> Dinero.de("10").restar(Dinero.de("10.01")));
        assertEquals(Dinero.CERO, Dinero.de("10").restar(Dinero.de("10")));
    }

    @Test
    @DisplayName("Las operaciones y comparaciones rechazan operandos nulos")
    void pruebaDeDineroOperacionesRechazanNulos() {
        Dinero dinero = Dinero.de("10");
        assertThrows(ValidacionException.class, () -> dinero.sumar(null));
        assertThrows(ValidacionException.class, () -> dinero.restar(null));
        assertThrows(ValidacionException.class, () -> dinero.esMayorOIgualQue(null));
        assertThrows(ValidacionException.class, () -> dinero.esMenorQue(null));
    }

    @Test
    @DisplayName("No se puede crear dinero vacío, con formato inválido o negativo")
    void pruebaDeDineroRechazaValoresInvalidos() {
        assertThrows(ValidacionException.class, () -> Dinero.de(""));
        assertThrows(ValidacionException.class, () -> Dinero.de("  "));
        assertThrows(ValidacionException.class, () -> Dinero.de("abc"));
        assertThrows(ValidacionException.class, () -> Dinero.de("-1"));
        assertThrows(ValidacionException.class,
                () -> Dinero.de(new BigDecimal("-0.01")));
    }

    @Test
    @DisplayName("Multiplicar por cero da cero")
    void pruebaDeDineroMultiplicarPorCeroDaCero() {
        assertEquals(Dinero.CERO, Dinero.de("50").por(0));
    }

    @Test
    @DisplayName("Se puede crear dinero desde un BigDecimal")
    void pruebaDeDineroSeCreaDesdeBigDecimal() {
        assertEquals(Dinero.de("50"), Dinero.de(new BigDecimal("50")));
    }

    @Test
    @DisplayName("equals respeta el contrato: mismo objeto, nulo, otro tipo y otro valor")
    void pruebaDeDineroEqualsRespetaElContrato() {
        Dinero dinero = Dinero.de("50");
        assertEquals(dinero, dinero);
        assertNotEquals(dinero, null);
        assertNotEquals(dinero, "50.00");
        assertNotEquals(dinero, Dinero.de("51"));
    }

    @Test
    @DisplayName("toString de cero muestra $0.00")
    void pruebaDeDineroToStringDeCero() {
        assertEquals("$0.00", Dinero.CERO.toString());
    }

    @Test
    @DisplayName("esMayorOIgualQue es verdadero si es mayor o igual, y falso si es menor")
    void pruebaDeDineroEsMayorOIgualQueDistingueMayorIgualYMenor() {
        assertTrue(Dinero.de("11").esMayorOIgualQue(Dinero.de("10")));
        assertTrue(Dinero.de("10").esMayorOIgualQue(Dinero.de("10.00")));
        assertFalse(Dinero.de("10").esMayorOIgualQue(Dinero.de("10.01")));
    }
}
