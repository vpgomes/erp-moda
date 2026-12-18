const rotas = {
    "painel": paginas.painel,
    "produtos": paginas.produtos,
    "categorias": paginas.categorias,
    "fornecedores": paginas.fornecedores,
    "clientes": paginas.clientes,
    "vendas": paginas.vendas,
    "vendas/nova": paginas.novaVenda,
    "exportar": paginas.exportar,
};

async function navegar() {
    const rota = location.hash.replace(/^#\/?/, "") || "painel";
    const pagina = rotas[rota] || rotas.painel;
    const menu = rota.split("/")[0];
    document.querySelectorAll(".lateral nav a").forEach((a) => {
        if (a.dataset.rota === menu) a.setAttribute("aria-current", "page");
        else a.removeAttribute("aria-current");
    });
    const modal = document.getElementById("modal");
    if (modal.open) modal.close();
    const main = document.getElementById("conteudo");
    main.innerHTML = `<p class="carregando">Carregando…</p>`;
    try {
        await pagina(main);
    } catch (e) {
        main.innerHTML = `<div class="vazio"><h2>Não foi possível carregar esta tela</h2><p>${ui.esc(e.message)}</p>
            <button class="botao" onclick="navegar()">Tentar de novo</button></div>`;
    }
    main.focus({ preventScroll: true });
}

window.addEventListener("hashchange", navegar);
navegar();
