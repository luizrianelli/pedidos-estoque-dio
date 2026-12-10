package br.com.luizrianelli.pedidos;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static br.com.luizrianelli.pedidos.Modelos.*;

@Service
class PedidoFacade {
    private final Catalogo catalogo;
    private final Map<Long, Pedido> pedidos = new LinkedHashMap<>();
    private long proximoId = 1;

    PedidoFacade(Catalogo catalogo) {
        this.catalogo = catalogo;
    }

    synchronized Pedido criar(NovoPedido entrada) {
        Map<Long, Long> quantidades = new LinkedHashMap<>();
        for (var item : entrada.itens()) {
            quantidades.merge(item.produtoId(), item.quantidade().longValue(), Long::sum);
        }

        List<ItemPedido> itens = quantidades.entrySet().stream()
                .map(item -> prepararItem(item.getKey(), item.getValue()))
                .toList();
        var subtotal = itens.stream().map(ItemPedido::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var desconto = PoliticaDesconto.POLITICAS.get(entrada.desconto()).calcular(subtotal);
        var pedido = new Pedido(proximoId, itens, subtotal, desconto, subtotal.subtract(desconto));

        catalogo.baixar(itens);
        pedidos.put(proximoId++, pedido);
        return pedido;
    }

    synchronized Pedido consultar(long id) {
        var pedido = pedidos.get(id);
        if (pedido == null) {
            throw new ResponseStatusException(NOT_FOUND, "Pedido " + id + " não encontrado.");
        }
        return pedido;
    }

    private ItemPedido prepararItem(long produtoId, long quantidade) {
        var produto = catalogo.consultar(produtoId);
        if (quantidade > produto.estoque()) {
            throw new ResponseStatusException(CONFLICT, "Estoque insuficiente para " + produto.nome() + ".");
        }
        return new ItemPedido(produtoId, produto.nome(), produto.preco(), (int) quantidade,
                produto.preco().multiply(BigDecimal.valueOf(quantidade)));
    }
}
