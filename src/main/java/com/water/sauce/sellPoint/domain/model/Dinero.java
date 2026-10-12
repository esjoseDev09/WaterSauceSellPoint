package com.water.sauce.sellPoint.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Dinero {
    private static final int ESCALA = 2;
    private static final RoundingMode REDONDEO = RoundingMode.HALF_UP;

    public static final Dinero CERO = new Dinero(BigDecimal.ZERO.setScale(ESCALA, REDONDEO));

    private final BigDecimal valor;

    private Dinero(BigDecimal valor) {
        this.valor = valor;
    }

    public static Dinero de(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El valor de dinero no puede ser nulo o vacío");
        }
        BigDecimal bd = new BigDecimal(valor);
        return de(bd);
    }

    public static Dinero de(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("El valor de dinero no puede ser nulo");
        }
        if (valor.signum() < 0) {
            throw new IllegalArgumentException("El dinero no puede ser negativo");
        }
        BigDecimal normalizado = valor.setScale(ESCALA, REDONDEO);
        return new Dinero(normalizado);
    }

    public Dinero sumar(Dinero otro) {
        if (otro == null) {
            throw new IllegalArgumentException("No se puede sumar dinero nulo");
        }
        return de(this.valor.add(otro.valor));
    }

    public Dinero restar(Dinero otro) {
        if (otro == null) {
            throw new IllegalArgumentException("No se puede restar dinero nulo");
        }
        BigDecimal resultado = this.valor.subtract(otro.valor);
        if (resultado.signum() < 0) {
            throw new IllegalArgumentException("El resultado no puede ser negativo");
        }
        return de(resultado);
    }

    public Dinero por(long cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        return de(this.valor.multiply(BigDecimal.valueOf(cantidad)));
    }

    public boolean esMayorOIgualQue(Dinero otro) {
        if (otro == null) {
            throw new IllegalArgumentException("No se puede comparar con dinero nulo");
        }
        return this.valor.compareTo(otro.valor) >= 0;
    }

    public boolean esMenorQue(Dinero otro) {
        if (otro == null) {
            throw new IllegalArgumentException("No se puede comparar con dinero nulo");
        }
        return this.valor.compareTo(otro.valor) < 0;
    }

    public boolean esPositivo() {
        return this.valor.signum() > 0;
    }

    public BigDecimal valor() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dinero dinero = (Dinero) o;
        return valor.compareTo(dinero.valor) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "$" + valor.toPlainString();
    }
}
