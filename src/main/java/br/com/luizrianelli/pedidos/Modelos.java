package br.com.luizrianelli.pedidos;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public final class Modelos {
    private Modelos() {}

    public enum Desconto { SEM_DESCONTO, PROMOCIONAL }

    public record NovoProduto(
            @NotBlank @Size(max = 100) String nome,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal preco,
            @NotNull @PositiveOrZero Integer estoque) {}

    public record Produto(long id, String nome, BigDecimal preco, int estoque) {}

    public record ItemSolicitado(
            @NotNull @Positive Long produtoId,
            @NotNull @Positive Integer quantidade) {}

    public record NovoPedido(
            @NotEmpty @Size(max = 100) List<@NotNull @Valid ItemSolicitado> itens,
            @NotNull Desconto desconto) {}

    public record ItemPedido(long produtoId, String nome, BigDecimal precoUnitario,
                             int quantidade, BigDecimal subtotal) {}

    public record Pedido(long id, List<ItemPedido> itens, BigDecimal subtotal,
                         BigDecimal desconto, BigDecimal total) {}
}
