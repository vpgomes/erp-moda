const ui = {
    esc(valor) {
        if (valor === null || valor === undefined) return "";
        return String(valor)
            .replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;").replaceAll("'", "&#39;");
    },

    moeda(valor) {
        return Number(valor || 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
    },

    numero(valor) {
        return Number(valor || 0).toLocaleString("pt-BR");
    },

    data(iso) {
        if (!iso) return "";
        const d = new Date(iso.length === 10 ? iso + "T00:00:00" : iso);
        return d.toLocaleDateString("pt-BR");
    },

    dataHora(iso) {
        if (!iso) return "";
        const d = new Date(iso);
        return d.toLocaleDateString("pt-BR") + " " + d.toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" });
    },

    cpf(v) {
        return v && v.length === 11 ? `${v.slice(0, 3)}.${v.slice(3, 6)}.${v.slice(6, 9)}-${v.slice(9)}` : v || "";
    },

    cnpj(v) {
        return v && v.length === 14
            ? `${v.slice(0, 2)}.${v.slice(2, 5)}.${v.slice(5, 8)}/${v.slice(8, 12)}-${v.slice(12)}` : v || "";
    },

    pagamento(f) {
        return { DINHEIRO: "Dinheiro", PIX: "Pix", CARTAO_DEBITO: "Cartão de débito",
            CARTAO_CREDITO: "Cartão de crédito", CREDIARIO: "Crediário" }[f] || f;
    },

    tamanho(t) {
        return t === "UNICO" ? "U" : t;
    },

    tag(sku) {
        return `<span class="tag">${ui.esc(sku)}</span>`;
    },

    tam(t) {
        return `<span class="tam" title="Tamanho ${t === "UNICO" ? "único" : ui.esc(t)}">${ui.esc(ui.tamanho(t))}</span>`;
    },

    avisar(mensagem, erro = false) {
        const el = document.createElement("div");
        el.className = "aviso" + (erro ? " erro" : "");
        el.textContent = mensagem;
        document.getElementById("avisos").appendChild(el);
        setTimeout(() => el.remove(), erro ? 6500 : 3500);
    },

    erro(e) {
        console.error(e);
        ui.avisar(e.message || "Algo deu errado", true);
    },

    formulario({ titulo, campos, valores = {}, botao = "Salvar", enviar }) {
        const modal = document.getElementById("modal");
        const form = document.getElementById("modal-form");
        document.getElementById("modal-titulo").textContent = titulo;
        const confirmar = document.getElementById("modal-confirmar");
        confirmar.textContent = botao;
        confirmar.className = "botao";

        const corpo = document.getElementById("modal-corpo");
        corpo.innerHTML = ui.montarCampos(campos, valores);

        form.onsubmit = async (ev) => {
            ev.preventDefault();
            ui.limparErros(corpo);
            const dados = ui.lerCampos(form, campos);
            confirmar.disabled = true;
            try {
                await enviar(dados);
                modal.close();
            } catch (e) {
                ui.mostrarErros(corpo, e);
            } finally {
                confirmar.disabled = false;
            }
        };
        modal.showModal();
        const primeiro = corpo.querySelector("input, select, textarea");
        if (primeiro) primeiro.focus();
    },

    confirmar({ titulo, mensagem, botao = "Excluir", perigo = true }) {
        return new Promise((resolver) => {
            const modal = document.getElementById("modal");
            const form = document.getElementById("modal-form");
            document.getElementById("modal-titulo").textContent = titulo;
            document.getElementById("modal-corpo").innerHTML = `<p>${ui.esc(mensagem)}</p>`;
            const confirmar = document.getElementById("modal-confirmar");
            confirmar.textContent = botao;
            confirmar.className = perigo ? "botao perigo" : "botao";
            let respondeu = false;
            form.onsubmit = (ev) => {
                ev.preventDefault();
                respondeu = true;
                modal.close();
                resolver(true);
            };
            modal.addEventListener("close", () => { if (!respondeu) resolver(false); }, { once: true });
            modal.showModal();
            confirmar.focus();
        });
    },

    montarCampos(campos, valores) {
        const grupos = [];
        campos.forEach((c) => {
            const ultimo = grupos[grupos.length - 1];
            if (c.linha && ultimo && ultimo.linha === c.linha) ultimo.itens.push(c);
            else grupos.push({ linha: c.linha, itens: [c] });
        });
        return grupos.map((g) => {
            const html = g.itens.map((c) => ui.campoHtml(c, valores[c.nome])).join("");
            if (g.itens.length === 1) return html;
            return `<div class="${g.itens.length === 3 ? "grade-3" : "grade-2"}">${html}</div>`;
        }).join("");
    },

    campoHtml(c, valor) {
        const id = "f-" + c.nome;
        const req = c.obrigatorio ? "required" : "";
        const v = valor === null || valor === undefined ? "" : valor;
        let controle;
        if (c.tipo === "select") {
            const opcoes = c.opcoes.map((o) =>
                `<option value="${ui.esc(o.valor)}" ${String(o.valor) === String(v) ? "selected" : ""}>${ui.esc(o.texto)}</option>`).join("");
            controle = `<select id="${id}" name="${c.nome}" ${req}><option value="">Selecione…</option>${opcoes}</select>`;
        } else if (c.tipo === "textarea") {
            controle = `<textarea id="${id}" name="${c.nome}" ${req}>${ui.esc(v)}</textarea>`;
        } else if (c.tipo === "checkbox") {
            return `<div class="campo" data-campo="${c.nome}"><label class="check"><input type="checkbox" id="${id}" name="${c.nome}" ${v !== false ? "checked" : ""}> ${ui.esc(c.rotulo)}</label></div>`;
        } else {
            const extra = c.tipo === "number" ? `step="${c.passo || 1}" ${c.min !== undefined ? `min="${c.min}"` : ""} inputmode="decimal"` : "";
            controle = `<input id="${id}" name="${c.nome}" type="${c.tipo || "text"}" value="${ui.esc(v)}" ${extra} ${req} ${c.somenteLeitura ? "readonly" : ""} ${c.placeholder ? `placeholder="${ui.esc(c.placeholder)}"` : ""}>`;
        }
        return `<div class="campo" data-campo="${c.nome}">
            <label for="${id}">${ui.esc(c.rotulo)}${c.obrigatorio ? "" : ' <span class="secundario-txt">(opcional)</span>'}</label>
            ${controle}
            ${c.dica ? `<div class="dica">${ui.esc(c.dica)}</div>` : ""}
        </div>`;
    },

    lerCampos(form, campos) {
        const dados = {};
        campos.forEach((c) => {
            const el = form.elements[c.nome];
            if (c.tipo === "checkbox") dados[c.nome] = el.checked;
            else if (c.tipo === "number" || c.numerico) dados[c.nome] = el.value === "" ? null : Number(el.value);
            else dados[c.nome] = el.value.trim() === "" ? null : el.value.trim();
        });
        return dados;
    },

    limparErros(corpo) {
        corpo.querySelectorAll(".erro-campo").forEach((e) => e.remove());
        corpo.querySelectorAll(".invalido").forEach((e) => e.classList.remove("invalido"));
        corpo.querySelectorAll(".erro-geral").forEach((e) => e.remove());
    },

    mostrarErros(corpo, e) {
        const campos = e.campos || {};
        let algum = false;
        Object.entries(campos).forEach(([nome, msg]) => {
            const campo = corpo.querySelector(`[data-campo="${nome}"]`);
            if (!campo) return;
            algum = true;
            campo.classList.add("invalido");
            const div = document.createElement("div");
            div.className = "erro-campo";
            div.textContent = msg;
            campo.appendChild(div);
        });
        if (!algum) {
            const p = document.createElement("p");
            p.className = "erro-geral selo alerta";
            p.style.display = "block";
            p.style.borderRadius = "6px";
            p.style.padding = "8px 12px";
            p.textContent = e.message;
            corpo.prepend(p);
        } else {
            const primeiro = corpo.querySelector(".invalido input, .invalido select");
            if (primeiro) primeiro.focus();
        }
    },
};

document.querySelectorAll("[data-fechar]").forEach((b) =>
    b.addEventListener("click", () => document.getElementById("modal").close()));
