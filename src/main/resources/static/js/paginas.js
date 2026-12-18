const TAMANHOS = ["PP", "P", "M", "G", "GG", "XG", "UNICO"];
const PAGAMENTOS = ["PIX", "DINHEIRO", "CARTAO_DEBITO", "CARTAO_CREDITO", "CREDIARIO"];

function cabecalho(titulo, descricao, acaoHtml = "") {
    return `<header class="cabecalho">
        <div><h1>${titulo}</h1>${descricao ? `<p>${descricao}</p>` : ""}</div>
        ${acaoHtml}
    </header>`;
}

function tabela(colunas, linhas, vazio) {
    if (!linhas.length) return `<div class="tabela-caixa"><div class="vazio">${vazio}</div></div>`;
    const ths = colunas.map((c) => `<th class="${c.num ? "num" : ""}">${c.t}</th>`).join("");
    return `<div class="tabela-caixa"><table><thead><tr>${ths}</tr></thead><tbody>${linhas.join("")}</tbody></table></div>`;
}

async function excluirRegistro(caminho, nome, aoConcluir) {
    const ok = await ui.confirmar({ titulo: "Excluir registro", mensagem: `Excluir ${nome}? Essa ação não pode ser desfeita.` });
    if (!ok) return;
    try {
        await api.excluir(caminho);
        ui.avisar(`${nome} excluído(a).`);
        aoConcluir();
    } catch (e) { ui.erro(e); }
}

const paginas = {

    async painel(main) {
        const d = await api.listar("/dashboard");
        const maxRank = Math.max(1, ...d.maisVendidos.map((r) => r.quantidade));

        const ranking = d.maisVendidos.length
            ? `<ol class="ranking">${d.maisVendidos.map((r) => `
                <li>
                    <span><strong>${ui.esc(r.nome)}</strong> ${ui.tag(r.sku)}</span>
                    <span>${ui.numero(r.quantidade)} pç · ${ui.moeda(r.faturamento)}</span>
                    <span class="barra-rank" aria-hidden="true"><span style="width:${(r.quantidade / maxRank) * 100}%"></span></span>
                </li>`).join("")}</ol>`
            : `<p class="secundario-txt">Nenhuma venda concluída ainda.</p>`;

        const reposicao = d.estoqueBaixo.length
            ? `<div class="reposicao">${d.estoqueBaixo.map((p) => `
                <div class="reposicao-item">
                    <span>${ui.tam(p.tamanho)} <strong>${ui.esc(p.nome)}</strong> <span class="secundario-txt">${ui.esc(p.cor)}</span></span>
                    <span class="estoque-baixo">${p.estoque} un.</span>
                    <span class="secundario-txt">${ui.tag(p.sku)} mínimo ${p.estoqueMinimo} · ${ui.esc(p.fornecedorNome)}</span>
                    <button class="acao" data-repor="${p.id}" data-sku="${ui.esc(p.sku)}">Dar entrada</button>
                </div>`).join("")}</div>`
            : `<p class="secundario-txt">Todas as peças estão acima do estoque mínimo.</p>`;

        const ultimas = tabela(
            [{ t: "Venda" }, { t: "Cliente" }, { t: "Pagamento" }, { t: "Total", num: true }],
            d.ultimasVendas.map((v) => `<tr>
                <td>#${v.id}<div class="secundario-txt">${ui.dataHora(v.dataVenda)}</div></td>
                <td>${ui.esc(v.clienteNome)}</td>
                <td>${ui.pagamento(v.formaPagamento)}</td>
                <td class="num"><strong>${ui.moeda(v.valorTotal)}</strong></td></tr>`),
            "Nenhuma venda registrada.");

        main.innerHTML = cabecalho("Painel da loja", "Como estão as vendas e o que precisa de reposição.",
            `<a class="botao" href="#/vendas/nova">Registrar venda</a>`) + `
            <section class="indicadores" aria-label="Indicadores">
                <div class="indicador"><div class="rotulo">Faturamento</div><div class="valor">${ui.moeda(d.faturamento)}</div>
                    <div class="extra">${ui.numero(d.totalVendas)} vendas concluídas</div></div>
                <div class="indicador"><div class="rotulo">Ticket médio</div><div class="valor">${ui.moeda(d.ticketMedio)}</div></div>
                <div class="indicador"><div class="rotulo">Peças vendidas</div><div class="valor">${ui.numero(d.pecasVendidas)}</div></div>
                <div class="indicador"><div class="rotulo">Em estoque</div><div class="valor">${ui.numero(d.unidadesEmEstoque)} un.</div>
                    <div class="extra">${ui.moeda(d.valorEstoqueCusto)} a preço de custo</div></div>
            </section>
            <div class="painel-colunas">
                <div>
                    <section class="bloco"><h2>Repor estoque (${d.estoqueBaixo.length})</h2>${reposicao}</section>
                    <section class="bloco"><h2>Últimas vendas</h2>${ultimas}</section>
                </div>
                <section class="bloco"><h2>Mais vendidas</h2>${ranking}</section>
            </div>`;

        main.querySelectorAll("[data-repor]").forEach((b) => b.addEventListener("click", () =>
            formularioEstoque(b.dataset.repor, b.dataset.sku, () => paginas.painel(main))));
    },

    async produtos(main, filtros = { busca: "", categoriaId: "", estoqueBaixo: false }) {
        const categorias = await api.listar("/categorias");
        const params = new URLSearchParams();
        if (filtros.busca) params.set("busca", filtros.busca);
        if (filtros.categoriaId) params.set("categoriaId", filtros.categoriaId);
        if (filtros.estoqueBaixo) params.set("estoqueBaixo", "true");
        const produtos = await api.listar("/produtos?" + params);

        const linhas = produtos.map((p) => `<tr>
            <td>${ui.tag(p.sku)}</td>
            <td><strong>${ui.esc(p.nome)}</strong>
                <div class="secundario-txt">${ui.esc(p.categoriaNome)} · ${ui.esc(p.fornecedorNome)}</div></td>
            <td>${ui.tam(p.tamanho)}</td>
            <td>${ui.esc(p.cor)}</td>
            <td class="num">${ui.moeda(p.precoVenda)}<div class="secundario-txt">custo ${ui.moeda(p.precoCusto)} · ${String(p.margemPercentual).replace(".", ",")}%</div></td>
            <td class="num"><span class="${p.estoqueBaixo ? "estoque-baixo" : ""}">${p.estoque}</span>
                <div class="secundario-txt">mín. ${p.estoqueMinimo}</div></td>
            <td>${p.ativo ? '<span class="selo ok">Ativo</span>' : '<span class="selo neutro">Inativo</span>'}</td>
            <td class="acoes">
                <button class="acao" data-estoque="${p.id}" data-sku="${ui.esc(p.sku)}">Estoque</button>
                <button class="acao" data-editar="${p.id}">Editar</button>
                <button class="acao perigo" data-excluir="${p.id}" data-nome="${ui.esc(p.sku)}">Excluir</button>
            </td></tr>`);

        main.innerHTML = cabecalho("Produtos", "Cada combinação de modelo, tamanho e cor é um SKU com estoque próprio.",
            `<button class="botao" id="novo">Cadastrar produto</button>`) + `
            <form class="barra" id="filtros" role="search">
                <input class="campo-busca" type="search" name="busca" placeholder="Buscar por nome, SKU ou cor" value="${ui.esc(filtros.busca)}" aria-label="Buscar produtos">
                <select name="categoriaId" aria-label="Categoria" style="width:auto">
                    <option value="">Todas as categorias</option>
                    ${categorias.map((c) => `<option value="${c.id}" ${String(c.id) === String(filtros.categoriaId) ? "selected" : ""}>${ui.esc(c.nome)}</option>`).join("")}
                </select>
                <label class="check"><input type="checkbox" name="estoqueBaixo" ${filtros.estoqueBaixo ? "checked" : ""}> Só estoque baixo</label>
                <button class="botao secundario" type="submit">Filtrar</button>
            </form>
            ${tabela([{ t: "SKU" }, { t: "Peça" }, { t: "Tam." }, { t: "Cor" }, { t: "Preço", num: true },
                { t: "Estoque", num: true }, { t: "Situação" }, { t: "" }], linhas,
                filtros.busca || filtros.categoriaId || filtros.estoqueBaixo
                    ? "Nenhum produto encontrado com esses filtros."
                    : "Nenhum produto cadastrado. Cadastre a primeira peça da coleção.")}`;

        const recarregar = () => paginas.produtos(main, filtros);
        main.querySelector("#filtros").addEventListener("submit", (ev) => {
            ev.preventDefault();
            const f = ev.target;
            paginas.produtos(main, { busca: f.busca.value.trim(), categoriaId: f.categoriaId.value, estoqueBaixo: f.estoqueBaixo.checked });
        });
        main.querySelector("#novo").addEventListener("click", () => formularioProduto(null, recarregar));
        main.querySelectorAll("[data-editar]").forEach((b) => b.addEventListener("click", async () =>
            formularioProduto(await api.listar("/produtos/" + b.dataset.editar), recarregar)));
        main.querySelectorAll("[data-estoque]").forEach((b) => b.addEventListener("click", () =>
            formularioEstoque(b.dataset.estoque, b.dataset.sku, recarregar)));
        main.querySelectorAll("[data-excluir]").forEach((b) => b.addEventListener("click", () =>
            excluirRegistro("/produtos/" + b.dataset.excluir, "o produto " + b.dataset.nome, recarregar)));
    },

    async categorias(main) {
        const lista = await api.listar("/categorias");
        const campos = [
            { nome: "nome", rotulo: "Nome", obrigatorio: true },
            { nome: "descricao", rotulo: "Descrição", tipo: "textarea" },
        ];
        main.innerHTML = cabecalho("Categorias", "Linhas da coleção usadas para organizar os produtos.",
            `<button class="botao" id="novo">Cadastrar categoria</button>`) +
            tabela([{ t: "Categoria" }, { t: "Descrição" }, { t: "Produtos", num: true }, { t: "" }],
                lista.map((c) => `<tr><td><strong>${ui.esc(c.nome)}</strong></td>
                    <td class="secundario-txt">${ui.esc(c.descricao)}</td>
                    <td class="num">${c.totalProdutos}</td>
                    <td class="acoes"><button class="acao" data-editar="${c.id}">Editar</button>
                    <button class="acao perigo" data-excluir="${c.id}" data-nome="${ui.esc(c.nome)}">Excluir</button></td></tr>`),
                "Nenhuma categoria cadastrada.");

        const recarregar = () => paginas.categorias(main);
        main.querySelector("#novo").addEventListener("click", () => ui.formulario({
            titulo: "Nova categoria", campos, botao: "Cadastrar categoria",
            enviar: async (d) => { await api.criar("/categorias", d); ui.avisar("Categoria cadastrada."); recarregar(); },
        }));
        main.querySelectorAll("[data-editar]").forEach((b) => b.addEventListener("click", () => {
            const c = lista.find((x) => String(x.id) === b.dataset.editar);
            ui.formulario({
                titulo: "Editar categoria", campos, valores: c, botao: "Salvar alterações",
                enviar: async (d) => { await api.atualizar("/categorias/" + c.id, d); ui.avisar("Categoria atualizada."); recarregar(); },
            });
        }));
        main.querySelectorAll("[data-excluir]").forEach((b) => b.addEventListener("click", () =>
            excluirRegistro("/categorias/" + b.dataset.excluir, "a categoria " + b.dataset.nome, recarregar)));
    },

    async fornecedores(main) {
        const lista = await api.listar("/fornecedores");
        const campos = [
            { nome: "razaoSocial", rotulo: "Razão social", obrigatorio: true },
            { nome: "cnpj", rotulo: "CNPJ", obrigatorio: true, placeholder: "00.000.000/0000-00", linha: 1 },
            { nome: "telefone", rotulo: "Telefone", linha: 1 },
            { nome: "email", rotulo: "E-mail", tipo: "email", linha: 2 },
            { nome: "cidade", rotulo: "Cidade", linha: 2 },
        ];
        main.innerHTML = cabecalho("Fornecedores", "Confecções e distribuidores que abastecem a loja.",
            `<button class="botao" id="novo">Cadastrar fornecedor</button>`) +
            tabela([{ t: "Fornecedor" }, { t: "CNPJ" }, { t: "Contato" }, { t: "Cidade" }, { t: "Produtos", num: true }, { t: "" }],
                lista.map((f) => `<tr><td><strong>${ui.esc(f.razaoSocial)}</strong></td>
                    <td>${ui.cnpj(f.cnpj)}</td>
                    <td>${ui.esc(f.email)}<div class="secundario-txt">${ui.esc(f.telefone)}</div></td>
                    <td>${ui.esc(f.cidade)}</td>
                    <td class="num">${f.totalProdutos}</td>
                    <td class="acoes"><button class="acao" data-editar="${f.id}">Editar</button>
                    <button class="acao perigo" data-excluir="${f.id}" data-nome="${ui.esc(f.razaoSocial)}">Excluir</button></td></tr>`),
                "Nenhum fornecedor cadastrado.");

        const recarregar = () => paginas.fornecedores(main);
        main.querySelector("#novo").addEventListener("click", () => ui.formulario({
            titulo: "Novo fornecedor", campos, botao: "Cadastrar fornecedor",
            enviar: async (d) => { await api.criar("/fornecedores", d); ui.avisar("Fornecedor cadastrado."); recarregar(); },
        }));
        main.querySelectorAll("[data-editar]").forEach((b) => b.addEventListener("click", () => {
            const f = lista.find((x) => String(x.id) === b.dataset.editar);
            ui.formulario({
                titulo: "Editar fornecedor", campos, valores: { ...f, cnpj: ui.cnpj(f.cnpj) }, botao: "Salvar alterações",
                enviar: async (d) => { await api.atualizar("/fornecedores/" + f.id, d); ui.avisar("Fornecedor atualizado."); recarregar(); },
            });
        }));
        main.querySelectorAll("[data-excluir]").forEach((b) => b.addEventListener("click", () =>
            excluirRegistro("/fornecedores/" + b.dataset.excluir, "o fornecedor " + b.dataset.nome, recarregar)));
    },

    async clientes(main, busca = "") {
        const lista = await api.listar("/clientes" + (busca ? "?busca=" + encodeURIComponent(busca) : ""));
        const campos = [
            { nome: "nome", rotulo: "Nome completo", obrigatorio: true },
            { nome: "cpf", rotulo: "CPF", obrigatorio: true, placeholder: "000.000.000-00", linha: 1 },
            { nome: "telefone", rotulo: "Telefone", linha: 1 },
            { nome: "email", rotulo: "E-mail", tipo: "email", linha: 2 },
            { nome: "cidade", rotulo: "Cidade", linha: 2 },
        ];
        main.innerHTML = cabecalho("Clientes", "Carteira de clientes e histórico de compras.",
            `<button class="botao" id="novo">Cadastrar cliente</button>`) + `
            <form class="barra" id="filtros" role="search">
                <input class="campo-busca" type="search" name="busca" placeholder="Buscar por nome ou CPF" value="${ui.esc(busca)}" aria-label="Buscar clientes">
                <button class="botao secundario" type="submit">Buscar</button>
            </form>` +
            tabela([{ t: "Cliente" }, { t: "CPF" }, { t: "Contato" }, { t: "Cidade" }, { t: "Cliente desde" }, { t: "Compras", num: true }, { t: "" }],
                lista.map((c) => `<tr><td><strong>${ui.esc(c.nome)}</strong></td>
                    <td>${ui.cpf(c.cpf)}</td>
                    <td>${ui.esc(c.email)}<div class="secundario-txt">${ui.esc(c.telefone)}</div></td>
                    <td>${ui.esc(c.cidade)}</td>
                    <td>${ui.data(c.dataCadastro)}</td>
                    <td class="num">${c.totalCompras}</td>
                    <td class="acoes"><button class="acao" data-editar="${c.id}">Editar</button>
                    <button class="acao perigo" data-excluir="${c.id}" data-nome="${ui.esc(c.nome)}">Excluir</button></td></tr>`),
                busca ? "Nenhum cliente encontrado." : "Nenhum cliente cadastrado.");

        const recarregar = () => paginas.clientes(main, busca);
        main.querySelector("#filtros").addEventListener("submit", (ev) => {
            ev.preventDefault();
            paginas.clientes(main, ev.target.busca.value.trim());
        });
        main.querySelector("#novo").addEventListener("click", () => ui.formulario({
            titulo: "Novo cliente", campos, botao: "Cadastrar cliente",
            enviar: async (d) => { await api.criar("/clientes", d); ui.avisar("Cliente cadastrado."); recarregar(); },
        }));
        main.querySelectorAll("[data-editar]").forEach((b) => b.addEventListener("click", () => {
            const c = lista.find((x) => String(x.id) === b.dataset.editar);
            ui.formulario({
                titulo: "Editar cliente", campos, valores: { ...c, cpf: ui.cpf(c.cpf) }, botao: "Salvar alterações",
                enviar: async (d) => { await api.atualizar("/clientes/" + c.id, d); ui.avisar("Cliente atualizado."); recarregar(); },
            });
        }));
        main.querySelectorAll("[data-excluir]").forEach((b) => b.addEventListener("click", () =>
            excluirRegistro("/clientes/" + b.dataset.excluir, "o cliente " + b.dataset.nome, recarregar)));
    },

    async vendas(main, status = "") {
        const lista = await api.listar("/vendas" + (status ? "?status=" + status : ""));
        const filtro = [["", "Todas"], ["CONCLUIDA", "Concluídas"], ["CANCELADA", "Canceladas"]]
            .map(([v, t]) => `<button class="botao ${v === status ? "" : "secundario"} pequeno" data-status="${v}" aria-pressed="${v === status}">${t}</button>`).join("");

        main.innerHTML = cabecalho("Vendas", "Cancelar uma venda devolve as peças ao estoque.",
            `<a class="botao" href="#/vendas/nova">Registrar venda</a>`) +
            `<div class="barra" role="group" aria-label="Filtrar por situação">${filtro}</div>` +
            tabela([{ t: "Venda" }, { t: "Cliente" }, { t: "Peças" }, { t: "Pagamento" }, { t: "Situação" }, { t: "Total", num: true }, { t: "" }],
                lista.map((v) => `<tr>
                    <td><strong>#${v.id}</strong><div class="secundario-txt">${ui.dataHora(v.dataVenda)}</div></td>
                    <td>${ui.esc(v.clienteNome)}</td>
                    <td>${v.itens.map((i) => `${i.quantidade}× ${ui.esc(i.produtoNome)} ${ui.tam(i.tamanho)}`).join("<br>")}</td>
                    <td>${ui.pagamento(v.formaPagamento)}</td>
                    <td>${v.status === "CONCLUIDA" ? '<span class="selo ok">Concluída</span>' : '<span class="selo alerta">Cancelada</span>'}</td>
                    <td class="num"><strong>${ui.moeda(v.valorTotal)}</strong>
                        ${Number(v.desconto) > 0 ? `<div class="secundario-txt">desconto ${ui.moeda(v.desconto)}</div>` : ""}</td>
                    <td class="acoes">${v.status === "CONCLUIDA"
                        ? `<button class="acao" data-editar="${v.id}">Editar</button>
                           <button class="acao perigo" data-cancelar="${v.id}">Cancelar</button>`
                        : `<button class="acao perigo" data-excluir="${v.id}">Excluir</button>`}</td>
                </tr>`),
                "Nenhuma venda por aqui. Registre a primeira venda no botão acima.");

        const recarregar = () => paginas.vendas(main, status);
        main.querySelectorAll("[data-status]").forEach((b) => b.addEventListener("click", () => paginas.vendas(main, b.dataset.status)));
        main.querySelectorAll("[data-editar]").forEach((b) => b.addEventListener("click", () => {
            const v = lista.find((x) => String(x.id) === b.dataset.editar);
            ui.formulario({
                titulo: `Editar venda #${v.id}`,
                campos: [
                    { nome: "formaPagamento", rotulo: "Forma de pagamento", tipo: "select", obrigatorio: true,
                        opcoes: PAGAMENTOS.map((p) => ({ valor: p, texto: ui.pagamento(p) })) },
                    { nome: "observacao", rotulo: "Observação", tipo: "textarea" },
                ],
                valores: v, botao: "Salvar alterações",
                enviar: async (d) => { await api.atualizar("/vendas/" + v.id, d); ui.avisar("Venda atualizada."); recarregar(); },
            });
        }));
        main.querySelectorAll("[data-cancelar]").forEach((b) => b.addEventListener("click", async () => {
            const ok = await ui.confirmar({ titulo: "Cancelar venda", botao: "Cancelar venda",
                mensagem: `Cancelar a venda #${b.dataset.cancelar}? As peças voltam para o estoque.` });
            if (!ok) return;
            try { await api.patch(`/vendas/${b.dataset.cancelar}/cancelar`); ui.avisar("Venda cancelada e estoque devolvido."); recarregar(); }
            catch (e) { ui.erro(e); }
        }));
        main.querySelectorAll("[data-excluir]").forEach((b) => b.addEventListener("click", () =>
            excluirRegistro("/vendas/" + b.dataset.excluir, "a venda #" + b.dataset.excluir, recarregar)));
    },

    async exportar(main) {
        const itens = [
            { id: "produtos", titulo: "Catálogo de produtos", texto: "SKU, tamanho, cor, preços, margem, estoque, categoria e fornecedor de cada peça." },
            { id: "vendas", titulo: "Vendas", texto: "Todas as vendas com cliente, pagamento, totais e a lista de itens vendidos." },
            { id: "clientes", titulo: "Clientes", texto: "Carteira de clientes com contato, cidade e número de compras." },
        ];
        main.innerHTML = cabecalho("Exportar dados", "Baixe as listas em JSON ou XML para usar em planilhas ou integrar com outros sistemas.") + `
            <div class="exportacoes">${itens.map((i) => `
                <section class="exportacao">
                    <h2>${i.titulo}</h2>
                    <p>${i.texto}</p>
                    <div class="botoes">
                        <a class="botao" href="/api/exportar/${i.id}?formato=json" download>Baixar JSON</a>
                        <a class="botao" href="/api/exportar/${i.id}?formato=xml" download>Baixar XML</a>
                        <button class="acao" data-previa="${i.id}">Pré-visualizar</button>
                    </div>
                </section>`).join("")}
            </div>
            <section id="area-previa" hidden>
                <div class="barra"><h2 id="previa-titulo"></h2>
                    <select id="previa-formato" aria-label="Formato da prévia" style="width:auto">
                        <option value="xml">XML</option><option value="json">JSON</option>
                    </select></div>
                <pre class="previa" id="previa" tabindex="0"></pre>
            </section>`;

        let atual = null;
        const mostrar = async () => {
            const formato = main.querySelector("#previa-formato").value;
            const area = main.querySelector("#area-previa");
            area.hidden = false;
            main.querySelector("#previa-titulo").textContent = "Prévia: " + itens.find((i) => i.id === atual).titulo;
            const pre = main.querySelector("#previa");
            pre.textContent = "Carregando…";
            try { pre.textContent = await api.textoExportacao(`/api/exportar/${atual}?formato=${formato}`); }
            catch (e) { pre.textContent = e.message; }
        };
        main.querySelectorAll("[data-previa]").forEach((b) => b.addEventListener("click", () => { atual = b.dataset.previa; mostrar(); }));
        main.querySelector("#previa-formato").addEventListener("change", () => atual && mostrar());
    },
};

async function formularioProduto(produto, aoSalvar) {
    const [categorias, fornecedores] = await Promise.all([api.listar("/categorias"), api.listar("/fornecedores")]);
    if (!categorias.length || !fornecedores.length) {
        ui.avisar("Cadastre ao menos uma categoria e um fornecedor antes de cadastrar produtos.", true);
        return;
    }
    const campos = [
        { nome: "nome", rotulo: "Nome da peça", obrigatorio: true, linha: 1 },
        { nome: "sku", rotulo: "SKU", obrigatorio: true, placeholder: "CAM-BAS-M-PT", linha: 1 },
        { nome: "tamanho", rotulo: "Tamanho", tipo: "select", obrigatorio: true, linha: 2,
            opcoes: TAMANHOS.map((t) => ({ valor: t, texto: t === "UNICO" ? "Único" : t })) },
        { nome: "cor", rotulo: "Cor", obrigatorio: true, linha: 2 },
        { nome: "categoriaId", rotulo: "Categoria", tipo: "select", obrigatorio: true, numerico: true, linha: 3,
            opcoes: categorias.map((c) => ({ valor: c.id, texto: c.nome })) },
        { nome: "fornecedorId", rotulo: "Fornecedor", tipo: "select", obrigatorio: true, numerico: true, linha: 3,
            opcoes: fornecedores.map((f) => ({ valor: f.id, texto: f.razaoSocial })) },
        { nome: "precoCusto", rotulo: "Preço de custo (R$)", tipo: "number", passo: "0.01", min: 0, obrigatorio: true, linha: 4 },
        { nome: "precoVenda", rotulo: "Preço de venda (R$)", tipo: "number", passo: "0.01", min: 0, obrigatorio: true, linha: 4 },
        { nome: "estoque", rotulo: "Estoque atual", tipo: "number", min: 0, obrigatorio: true, linha: 5,
            somenteLeitura: !!produto, dica: produto ? "Para mudar, use o botão Estoque na lista." : "" },
        { nome: "estoqueMinimo", rotulo: "Estoque mínimo", tipo: "number", min: 0, obrigatorio: true, linha: 5,
            dica: "Abaixo disso a peça aparece em Repor estoque." },
        { nome: "descricao", rotulo: "Descrição", tipo: "textarea" },
        { nome: "ativo", rotulo: "Disponível para venda", tipo: "checkbox" },
    ];
    const valores = produto || { estoque: 0, estoqueMinimo: 3, ativo: true };
    ui.formulario({
        titulo: produto ? "Editar produto" : "Novo produto",
        campos, valores, botao: produto ? "Salvar alterações" : "Cadastrar produto",
        enviar: async (d) => {
            if (produto) await api.atualizar("/produtos/" + produto.id, d);
            else await api.criar("/produtos", d);
            ui.avisar(produto ? "Produto atualizado." : "Produto cadastrado.");
            aoSalvar();
        },
    });
}

function formularioEstoque(id, sku, aoSalvar) {
    ui.formulario({
        titulo: "Ajustar estoque de " + sku,
        campos: [
            { nome: "quantidade", rotulo: "Quantidade", tipo: "number", obrigatorio: true,
                dica: "Use número positivo para entrada (ex.: 10) e negativo para saída (ex.: -2)." },
            { nome: "motivo", rotulo: "Motivo", obrigatorio: true, placeholder: "Entrada de mercadoria, avaria, inventário…" },
        ],
        botao: "Ajustar estoque",
        enviar: async (d) => {
            const p = await api.criar(`/produtos/${id}/estoque`, d);
            ui.avisar(`Estoque de ${p.sku} agora é ${p.estoque} un.`);
            aoSalvar();
        },
    });
}
