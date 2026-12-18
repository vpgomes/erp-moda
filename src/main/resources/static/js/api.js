class ErroApi extends Error {
    constructor(status, corpo) {
        super((corpo && corpo.mensagem) || `Erro ${status} ao falar com o servidor`);
        this.status = status;
        this.campos = (corpo && corpo.campos) || {};
    }
}

const api = {
    async requisitar(metodo, caminho, corpo) {
        const opcoes = { method: metodo, headers: { Accept: "application/json" } };
        if (corpo !== undefined) {
            opcoes.headers["Content-Type"] = "application/json";
            opcoes.body = JSON.stringify(corpo);
        }
        let resposta;
        try {
            resposta = await fetch("/api" + caminho, opcoes);
        } catch (e) {
            throw new ErroApi(0, { mensagem: "Sem conexão com o servidor. Verifique se a aplicação está rodando." });
        }
        if (resposta.status === 204) return null;
        const texto = await resposta.text();
        let dados = null;
        try { dados = texto ? JSON.parse(texto) : null; } catch (e) { dados = null; }
        if (!resposta.ok) throw new ErroApi(resposta.status, dados);
        return dados;
    },
    listar: (caminho) => api.requisitar("GET", caminho),
    criar: (caminho, dados) => api.requisitar("POST", caminho, dados),
    atualizar: (caminho, dados) => api.requisitar("PUT", caminho, dados),
    excluir: (caminho) => api.requisitar("DELETE", caminho),
    patch: (caminho) => api.requisitar("PATCH", caminho),

    async textoExportacao(url) {
        const r = await fetch(url);
        const t = await r.text();
        if (!r.ok) {
            let corpo = null;
            try { corpo = JSON.parse(t); } catch (e) { }
            throw new ErroApi(r.status, corpo);
        }
        return t;
    },
};
