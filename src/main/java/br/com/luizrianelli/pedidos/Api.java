package br.com.luizrianelli.pedidos;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static br.com.luizrianelli.pedidos.Modelos.*;

@RestController
class Api {
    private final Catalogo catalogo;
    private final PedidoFacade pedidos;

    Api(Catalogo catalogo, PedidoFacade pedidos) {
        this.catalogo = catalogo;
        this.pedidos = pedidos;
    }

    @PostMapping("/produtos")
    ResponseEntity<Produto> cadastrar(@Valid @RequestBody NovoProduto entrada) {
        var produto = catalogo.cadastrar(entrada);
        return ResponseEntity.created(URI.create("/produtos/" + produto.id())).body(produto);
    }

    @GetMapping("/produtos")
    List<Produto> listar() {
        return catalogo.listar();
    }

    @GetMapping("/produtos/{id}")
    Produto consultarProduto(@PathVariable long id) {
        return catalogo.consultar(id);
    }

    @PostMapping("/pedidos")
    ResponseEntity<Pedido> criar(@Valid @RequestBody NovoPedido entrada) {
        var pedido = pedidos.criar(entrada);
        return ResponseEntity.created(URI.create("/pedidos/" + pedido.id())).body(pedido);
    }

    @GetMapping("/pedidos/{id}")
    Pedido consultarPedido(@PathVariable long id) {
        return pedidos.consultar(id);
    }
}
