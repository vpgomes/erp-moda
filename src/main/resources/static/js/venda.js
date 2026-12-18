paginas.novaVenda = async function (main) {
    const [produtos, clientes] = await Promise.all([api.listar("/produtos"), api.listar("/clientes")]);
    const vendaveis = produtos.filter((p) => p.ativo);
    const carrinho = new Map();

    main.innerHTML = cabecalho("Nova venda", "Adicione as peças ao cupom. O estoque é baixado quando a venda é finalizada.",
        `<a class="botao secundario" href="#/vendas">Voltar para vendas</a>`) + `
        <div class="pdv">
            <section aria-label="Catálogo">
                <div class="barra">
                    <input class="campo-busca" type="search" id="busca-peca" placeholder="Buscar peça por nome, SKU ou cor" aria-label="Buscar peça">
                </div>
                <div class="catalogo" id="catalogo"></div>
            </section>
            <form class="cupom" id="cupom" novalidate>
                <h2>Cupom</h2>
                <div class="campo">
                    <label for="cliente">Cliente</label>
                    <select id="cliente" required>
                        <option value="">Selecione o cliente…</option>
                        ${clientes.map((c) => `<option value="${c.id}">${ui.esc(c.nome)} · ${ui.cpf(c.cpf)}</option>`).join("")}
                    </select>
                </div>
                <ul class="cupom-itens" id="itens"></ul>
                <div class="grade-2">
                    <div class="campo">
                        <label for="pagamento">Pagamento</label>
                        <select id="pagamento">
                            ${PAGAMENTOS.map((p) => `<option value="${p}">${ui.pagamento(p)}</option>`).join("")}
                        </select>
                    </div>
                    <div class="campo">
                        <label for="desconto">Desconto (R$)</label>
                        <input id="desconto" type="number" min="0" step="0.01" value="0" inputmode="decimal">
                    </div>
                </div>
                <div class="campo">
                    <label for="observacao">Observação <span class="secundario-txt">(opcional)</span></label>
                    <input id="observacao" maxlength="255">
                </div>
                <div class="totais" id="totais"></div>
                <button class="botao" type="submit" id="finalizar">Finalizar venda</button>
            </form>
        </div>`;

    const catalogo = main.querySelector("#catalogo");
    const itensEl = main.querySelector("#itens");
    const totaisEl = main.querySelector("#totais");
    const descontoEl = main.querySelector("#desconto");

    function desenharCatalogo(filtro = "") {
        const f = filtro.toLowerCase();
        const lista = vendaveis.filter((p) => !f || p.nome.toLowerCase().includes(f)
            || p.sku.toLowerCase().includes(f) || p.cor.toLowerCase().includes(f));
        catalogo.innerHTML = lista.length ? lista.map((p) => {
            const noCupom = carrinho.get(p.id) || 0;
            const resta = p.estoque - noCupom;
            return `<div class="peca">
                ${ui.tam(p.tamanho)}
                <div><strong>${ui.esc(p.nome)}</strong> <span class="secundario-txt">${ui.esc(p.cor)}</span>
                    <div class="secundario-txt">${resta > 0 ? `${resta} disponível(is)` : '<span class="estoque-baixo">sem estoque</span>'}</div></div>
                ${ui.tag(p.sku)}
                <span style="display:flex;gap:10px;align-items:center">
                    <span class="preco">${ui.moeda(p.precoVenda)}</span>
                    <button type="button" class="botao pequeno" data-add="${p.id}" ${resta > 0 ? "" : "disabled"} aria-label="Adicionar ${ui.esc(p.nome)} ${ui.esc(p.tamanho)} ao cupom">Adicionar</button>
                </span>
            </div>`;
        }).join("") : `<div class="vazio">Nenhuma peça encontrada.</div>`;
        catalogo.querySelectorAll("[data-add]").forEach((b) => b.addEventListener("click", () => alterar(Number(b.dataset.add), 1)));
    }

    function subtotal() {
        let s = 0;
        carrinho.forEach((qtd, id) => { s += qtd * Number(vendaveis.find((p) => p.id === id).precoVenda); });
        return s;
    }

    function desenharCupom() {
        itensEl.innerHTML = carrinho.size ? [...carrinho].map(([id, qtd]) => {
            const p = vendaveis.find((x) => x.id === id);
            return `<li>
                <span>${ui.tam(p.tamanho)} ${ui.esc(p.nome)}<div class="secundario-txt">${ui.esc(p.cor)} · ${ui.moeda(p.precoVenda)} cada</div></span>
                <strong>${ui.moeda(qtd * p.precoVenda)}</strong>
                <span class="qtd">
                    <button type="button" data-menos="${id}" aria-label="Diminuir quantidade">−</button>
                    <span aria-live="polite">${qtd}</span>
                    <button type="button" data-mais="${id}" aria-label="Aumentar quantidade" ${qtd >= p.estoque ? "disabled" : ""}>+</button>
                </span>
            </li>`;
        }).join("") : `<li class="secundario-txt" style="display:block">Nenhuma peça no cupom ainda.</li>`;

        const sub = subtotal();
        const desc = Math.max(0, Number(descontoEl.value) || 0);
        const total = Math.max(0, sub - desc);
        const pecas = [...carrinho.values()].reduce((a, b) => a + b, 0);
        totaisEl.innerHTML = `
            <span>Subtotal (${pecas} pç)</span><span>${ui.moeda(sub)}</span>
            <span>Desconto</span><span>− ${ui.moeda(desc)}</span>
            <span><strong>Total</strong></span><span class="total">${ui.moeda(total)}</span>`;
        main.querySelector("#finalizar").disabled = carrinho.size === 0;

        itensEl.querySelectorAll("[data-mais]").forEach((b) => b.addEventListener("click", () => alterar(Number(b.dataset.mais), 1)));
        itensEl.querySelectorAll("[data-menos]").forEach((b) => b.addEventListener("click", () => alterar(Number(b.dataset.menos), -1)));
    }

    function alterar(id, delta) {
        const p = vendaveis.find((x) => x.id === id);
        const nova = (carrinho.get(id) || 0) + delta;
        if (nova <= 0) carrinho.delete(id);
        else if (nova <= p.estoque) carrinho.set(id, nova);
        desenharCupom();
        desenharCatalogo(main.querySelector("#busca-peca").value);
    }

    main.querySelector("#busca-peca").addEventListener("input", (e) => desenharCatalogo(e.target.value));
    descontoEl.addEventListener("input", desenharCupom);

    main.querySelector("#cupom").addEventListener("submit", async (ev) => {
        ev.preventDefault();
        const clienteId = main.querySelector("#cliente").value;
        if (!clienteId) {
            ui.avisar("Selecione o cliente da venda.", true);
            main.querySelector("#cliente").focus();
            return;
        }
        const botao = main.querySelector("#finalizar");
        botao.disabled = true;
        try {
            const venda = await api.criar("/vendas", {
                clienteId: Number(clienteId),
                formaPagamento: main.querySelector("#pagamento").value,
                desconto: Number(descontoEl.value) || 0,
                observacao: main.querySelector("#observacao").value.trim() || null,
                itens: [...carrinho].map(([produtoId, quantidade]) => ({ produtoId, quantidade })),
            });
            ui.avisar(`Venda #${venda.id} finalizada: ${ui.moeda(venda.valorTotal)}.`);
            location.hash = "#/vendas";
        } catch (e) {
            ui.erro(e);
            botao.disabled = false;
        }
    });

    desenharCatalogo();
    desenharCupom();
};
