const status = document.querySelector('#status');
const catalogo = document.querySelector('#catalogo');
const resultado = document.querySelector('#resultado');
const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

function informar(mensagem, erro = false) {
    status.textContent = mensagem;
    status.classList.toggle('erro', erro);
}

async function api(url, dados) {
    const resposta = await fetch(url, dados === undefined ? {} : {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(dados)
    });
    const corpo = await resposta.json();
    if (!resposta.ok) throw new Error(corpo.mensagem || 'Falha na operação.');
    return corpo;
}

async function atualizarCatalogo() {
    const produtos = await api('/produtos');
    catalogo.replaceChildren();
    document.querySelector('#vazio').hidden = produtos.length > 0;
    for (const produto of produtos) {
        const linha = catalogo.insertRow();
        for (const valor of [produto.nome, moeda.format(produto.preco), produto.estoque]) {
            linha.insertCell().textContent = valor;
        }
        const quantidade = document.createElement('input');
        quantidade.type = 'number';
        quantidade.min = '0';
        quantidade.max = produto.estoque;
        quantidade.value = '0';
        quantidade.dataset.produto = produto.id;
        quantidade.setAttribute('aria-label', 'Quantidade de ' + produto.nome);
        linha.insertCell().append(quantidade);
    }
}

function mostrarPedido(pedido) {
    const resumo = document.createElement('p');
    resumo.textContent = 'Pedido #' + pedido.id + ' · Total ' + moeda.format(pedido.total)
        + ' · Desconto ' + moeda.format(pedido.desconto);
    const itens = document.createElement('ul');
    for (const item of pedido.itens) {
        const linha = document.createElement('li');
        linha.textContent = item.quantidade + ' × ' + item.nome + ' · ' + moeda.format(item.subtotal);
        itens.append(linha);
    }
    resultado.replaceChildren(resumo, itens);
}

function aoEnviar(id, executar) {
    document.querySelector(id).addEventListener('submit', async evento => {
        evento.preventDefault();
        const formulario = evento.currentTarget;
        const botoes = document.querySelectorAll('button');
        botoes.forEach(botao => botao.disabled = true);
        informar('');
        try {
            await executar(formulario, new FormData(formulario));
        } catch (erro) {
            informar(erro.message, true);
        } finally {
            botoes.forEach(botao => botao.disabled = false);
        }
    });
}

aoEnviar('#produto', async (formulario, dados) => {
    await api('/produtos', {
        nome: dados.get('nome'), preco: Number(dados.get('preco')), estoque: Number(dados.get('estoque'))
    });
    formulario.reset();
    await atualizarCatalogo();
    informar('Produto cadastrado.');
});

aoEnviar('#pedido', async (formulario, dados) => {
    const itens = Array.from(catalogo.querySelectorAll('input'))
        .filter(campo => Number(campo.value) > 0)
        .map(campo => ({ produtoId: Number(campo.dataset.produto), quantidade: Number(campo.value) }));
    if (itens.length === 0) throw new Error('Informe a quantidade de pelo menos um produto.');
    const pedido = await api('/pedidos', { itens, desconto: dados.get('desconto') });
    mostrarPedido(pedido);
    document.querySelector('#consulta input').value = pedido.id;
    await atualizarCatalogo();
    informar('Pedido #' + pedido.id + ' confirmado.');
});

aoEnviar('#consulta', async (formulario, dados) => {
    resultado.replaceChildren();
    mostrarPedido(await api('/pedidos/' + encodeURIComponent(dados.get('id'))));
});

atualizarCatalogo().catch(erro => informar(erro.message, true));