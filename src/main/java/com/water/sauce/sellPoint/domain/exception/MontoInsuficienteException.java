package com.water.sauce.sellPoint.domain.exception;

import com.water.sauce.sellPoint.domain.model.Dinero;

public class MontoInsuficienteException extends DominioException {
  private final Dinero total;
  private final Dinero recibido;

  public MontoInsuficienteException(Dinero total, Dinero recibido) {
    super("El monto recibido " + recibido + " es menor al total " + total);
    this.total = total;
    this.recibido = recibido;
  }

  public Dinero getTotal() {
    return total;
  }

  public Dinero getRecibido() {
    return recibido;
  }

  public Dinero getFaltante() {
    return total.restar(recibido);
  }
}
