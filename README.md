# Controle de Pedidos e Estoque

Projeto do desafio **Design Patterns com Java: Dos Clássicos (GoF) ao Spring Framework** da DIO. A aplicação cadastra produtos, registra pedidos, baixa o estoque e permite consultar os pedidos pela API REST ou pela interface web.

## Executar

Requisitos: Java 21 e Maven 3.9+. Abra um terminal na pasta do projeto.

```text
mvn spring-boot:run
```

Abra [http://localhost:8080](http://localhost:8080). Cadastre um produto, informe a quantidade na tabela e confirme o pedido. Os dados ficam em memória durante a execução e são reiniciados ao parar a aplicação.

## Padrões aplicados

| Padrão | Implementação |
| --- | --- |
| Facade | `PedidoFacade.criar` oferece uma única operação ao controller. Ela reúne itens repetidos, verifica o estoque, calcula o desconto e registra a baixa e o pedido. |
| Strategy | `PoliticaDesconto` define o cálculo. A fachada seleciona a estratégia enviada no pedido. `SEM_DESCONTO` retorna zero e `PROMOCIONAL` aplica 10% sobre o subtotal. |

As quantidades de itens repetidos são somadas antes da validação. Todos os itens são validados antes de qualquer baixa. A fachada serializa a criação de pedidos para impedir que duas requisições consumam simultaneamente o mesmo saldo. Os valores monetários usam `BigDecimal`.

## API

| Método | Rota | Resultado |
| --- | --- | --- |
| POST | `/produtos` | Cadastra um produto (201) |
| GET | `/produtos` | Lista o estoque (200) |
| GET | `/produtos/{id}` | Consulta um produto (200) |
| POST | `/pedidos` | Registra pedido (201) ou informa estoque insuficiente (409) |
| GET | `/pedidos/{id}` | Consulta um pedido (200) |

A API retorna 400 para dados inválidos e 404 quando um produto ou pedido solicitado não existe.

### Demonstração no PowerShell

Execute com a aplicação recém-iniciada.

```powershell
$api = 'http://localhost:8080'
$produto = Invoke-RestMethod "$api/produtos" -Method Post -ContentType 'application/json' -Body '{"nome":"Caderno","preco":25.00,"estoque":5}'
$itens = @{ itens = @(@{ produtoId = $produto.id; quantidade = 2 }); desconto = 'PROMOCIONAL' } | ConvertTo-Json -Depth 4
Invoke-RestMethod "$api/pedidos" -Method Post -ContentType 'application/json' -Body $itens
Invoke-RestMethod "$api/produtos"
```

O primeiro pedido tem subtotal de R$ 50,00, desconto de R$ 5,00, total de R$ 45,00 e deixa três unidades em estoque.

```powershell
$itens = @{ itens = @(@{ produtoId = $produto.id; quantidade = 4 }); desconto = 'SEM_DESCONTO' } | ConvertTo-Json -Depth 4
try {
    Invoke-RestMethod "$api/pedidos" -Method Post -ContentType 'application/json' -Body $itens
} catch {
    $_.Exception.Response.StatusCode
}
Invoke-RestMethod "$api/produtos"
```

O segundo pedido recebe HTTP 409 e o estoque continua com três unidades.

## Referências do desafio

- [Laboratório DIO com Java puro](https://github.com/digitalinnovationone/lab-padroes-projeto-java)
- [Laboratório DIO com Spring](https://github.com/digitalinnovationone/lab-padroes-projeto-spring)
