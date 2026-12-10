package br.com.luizrianelli.pedidos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@FunctionalInterface
interface PoliticaDesconto {
    Map<Modelos.Desconto, PoliticaDesconto> POLITICAS = Map.of(
            Modelos.Desconto.SEM_DESCONTO, subtotal -> BigDecimal.ZERO.setScale(2),
            Modelos.Desconto.PROMOCIONAL, subtotal -> subtotal.multiply(new BigDecimal("0.10"))
                    .setScale(2, RoundingMode.HALF_UP));

    BigDecimal calcular(BigDecimal subtotal);
}
