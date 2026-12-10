package br.com.luizrianelli.pedidos;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static br.com.luizrianelli.pedidos.Modelos.*;

@Component
class Catalogo {
    private final Map<Long, Produto> produtos = new LinkedHashMap<>();
    private long proximoId = 1;

    synchronized Produto cadastrar(NovoProduto entrada) {
        var produto = new Produto(proximoId++, entrada.nome().strip(),
                entrada.preco().setScale(2), entrada.estoque());
        produtos.put(produto.id(), produto);
        return produto;
    }

    synchronized List<Produto> listar() {
        return List.copyOf(produtos.values());
    }

    synchronized Produto consultar(long id) {
        var produto = produtos.get(id);
        if (produto == null) {
            throw new ResponseStatusException(NOT_FOUND, "Produto " + id + " não encontrado.");
        }
        return produto;
    }

    synchronized void baixar(List<ItemPedido> itens) {
        for (var item : itens) {
            var produto = consultar(item.produtoId());
            produtos.put(produto.id(), new Produto(produto.id(), produto.nome(),
                    produto.preco(), produto.estoque() - item.quantidade()));
        }
    }
}
