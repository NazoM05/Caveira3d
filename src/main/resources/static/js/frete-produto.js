// Frete por CEP na página do produto: ViaCEP descobre o estado (como no checkout) e o servidor cota com as
// mesmas regras do checkout (/frete/estimar). Nada é gravado; o valor final é o recalculado no pedido.
(() => {
    const form = document.querySelector("[data-frete-produto]");
    if (!form) return;
    const campo = form.querySelector(".detalhes-frete-cep");
    const botao = form.querySelector(".detalhes-frete-btn");
    const status = form.querySelector(".detalhes-frete-status");
    const lista = form.querySelector(".detalhes-frete-opcoes");
    const motivo = form.querySelector(".detalhes-frete-motivo");
    const brl = (v) => Number(v).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
    let consulta = 0;

    const limpar = () => { lista.hidden = true; lista.replaceChildren(); motivo.hidden = true; };
    const aviso = (texto, erro) => { status.textContent = texto; status.classList.toggle("erro", !!erro); };

    campo.addEventListener("input", () => {
        const d = campo.value.replace(/\D/g, "").slice(0, 8);
        campo.value = d.length > 5 ? d.slice(0, 5) + "-" + d.slice(5) : d;
    });

    function escolhas() {
        const tamanho = document.querySelector(".js-add-carrinho")?.dataset.tamanho || "";
        const quantidade = document.getElementById("quantidade")?.value || "1";
        const material = document.querySelector('.detalhes-materiais input[name="material"]:checked')?.value || "";
        return { tamanho, quantidade, material };
    }

    function mostrar(dados, uf) {
        const opcoes = dados.cotacao?.opcoes || [];
        if (!opcoes.length) { aviso("Não encontramos opção de entrega para esse CEP. Fale com a gente pelo WhatsApp.", true); return; }
        opcoes.forEach((o) => {
            const li = document.createElement("li");
            const nome = document.createElement("span");
            nome.className = "detalhes-frete-nome";
            nome.textContent = o.nome;
            const prazo = document.createElement("span");
            prazo.className = "detalhes-frete-prazo";
            prazo.textContent = o.prazoDias > 0 ? `até ${o.prazoDias} ${o.prazoDias === 1 ? "dia útil" : "dias úteis"}` : "";
            const valor = document.createElement("strong");
            valor.className = "detalhes-frete-valor";
            valor.textContent = o.gratis || Number(o.valor) === 0 ? "Grátis" : brl(o.valor);
            li.append(nome, prazo, valor);
            lista.append(li);
        });
        lista.hidden = false;
        const minimo = dados.minimoFreteGratis;
        if (opcoes.some((o) => o.gratis) && minimo != null) {
            motivo.textContent = `Frete grátis: compras a partir de ${brl(minimo)} com entrega em ${uf}.`;
            motivo.hidden = false;
        } else if (dados.cotacao.faltaParaFreteGratis) {
            motivo.textContent = `Faltam ${brl(dados.cotacao.faltaParaFreteGratis)} para frete grátis em ${uf}.`;
            motivo.hidden = false;
        }
        aviso("");
    }

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        const cep = campo.value.replace(/\D/g, "");
        limpar();
        if (cep.length !== 8) { aviso("Digite os 8 números do CEP.", true); campo.focus(); return; }
        const id = ++consulta;
        botao.disabled = true;
        aviso("Calculando...");
        try {
            const via = await fetch(`https://viacep.com.br/ws/${cep}/json/`);
            const endereco = via.ok ? await via.json() : null;
            if (id !== consulta) return;
            if (!endereco || endereco.erro || !endereco.uf) { aviso("CEP não encontrado. Confira os números e tente de novo.", true); return; }
            const p = new URLSearchParams({ cep, uf: endereco.uf, produto: form.dataset.produto, ...escolhas() });
            const r = await fetch(`/frete/estimar?${p}`, { headers: { Accept: "application/json" } });
            const dados = await r.json().catch(() => ({}));
            if (id !== consulta) return;
            if (dados.erro || !r.ok) { aviso(dados.erro || "Não foi possível calcular agora. Tente de novo em instantes.", true); return; }
            mostrar(dados, endereco.uf);
        } catch (_) {
            if (id === consulta) aviso("Não foi possível calcular agora. Tente de novo em instantes.", true);
        } finally {
            if (id === consulta) botao.disabled = false;
        }
    });

    // trocou quantidade, tamanho ou material: o resultado antigo deixa de valer
    document.addEventListener("change", (e) => {
        if (e.target.closest("#quantidade, .detalhes-materiais") && !lista.hidden) { limpar(); aviso("Escolha alterada: calcule de novo."); }
    });
})();
