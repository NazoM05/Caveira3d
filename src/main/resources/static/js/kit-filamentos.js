// Monte seu kit: soma os carretéis, mostra a faixa de desconto e põe tudo no carrinho (localStorage).
// O preço que vale é o do servidor no fechamento da compra (PedidoService); aqui é só a prévia.
(() => {
    const raiz = document.querySelector("[data-kit]");
    if (!raiz) return;
    const CHAVE = "caveira3d_carrinho_v1";
    const faixas = (raiz.dataset.faixas || "").split(";").filter(Boolean)
        .map((f) => f.split(":").map(Number)).sort((a, b) => a[0] - b[0]);
    const brl = (v) => v.toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
    const itens = [...raiz.querySelectorAll(".kit-item")];
    const $ = (s) => raiz.querySelector(s);
    const qtd = (li) => Math.max(0, Math.floor(Number(li.querySelector(".kit-input")?.value) || 0));

    function pctPara(kg) {
        let pct = 0;
        faixas.forEach(([min, p]) => { if (kg >= min) pct = Math.max(pct, p); });
        return pct;
    }

    function atualizar() {
        let kg = 0, cheio = 0;
        itens.forEach((li) => { const q = qtd(li); kg += q; cheio += q * Number(li.dataset.preco); });
        const pct = pctPara(kg);
        // mesmo arredondamento do servidor: desconto por carretel, em centavos
        let total = 0;
        itens.forEach((li) => { total += qtd(li) * Math.round(Number(li.dataset.preco) * (100 - pct)) / 100; });
        $(".js-kit-kg").textContent = kg + " kg";
        $(".js-kit-cheio").textContent = brl(cheio);
        $(".kit-resumo-desconto").hidden = pct === 0;
        $(".js-kit-pct").textContent = "Desconto de " + pct + "%";
        $(".js-kit-desconto").textContent = "− " + brl(cheio - total);
        $(".js-kit-total").textContent = brl(total);
        const proxima = faixas.find(([min]) => kg < min);
        $(".js-kit-dica").textContent = proxima
            ? "Faltam " + (proxima[0] - kg) + " kg para " + proxima[1] + "% de desconto."
            : (faixas.length ? "Você alcançou o maior desconto." : "");
        raiz.querySelectorAll(".kit-faixas li").forEach((f) => f.classList.toggle("atingida", kg >= Number(f.dataset.kg)));
        $(".js-kit-adicionar").disabled = kg === 0;
    }

    itens.forEach((li) => {
        const input = li.querySelector(".kit-input");
        if (!input) return;
        const max = Number(input.max) || 0;
        const definir = (v) => { input.value = Math.min(Math.max(0, v), max); atualizar(); };
        li.querySelector(".kit-menos").addEventListener("click", () => definir(qtd(li) - 1));
        li.querySelector(".kit-mais").addEventListener("click", () => definir(qtd(li) + 1));
        input.addEventListener("change", () => definir(qtd(li)));
    });

    $(".js-kit-adicionar").addEventListener("click", () => {
        let lista = [];
        try { lista = JSON.parse(localStorage.getItem(CHAVE) || "[]"); } catch { lista = []; }
        if (!Array.isArray(lista)) lista = [];
        itens.forEach((li) => {
            const q = qtd(li);
            if (!q) return;
            const tamanho = String(li.dataset.tamanho || "UNICO").toUpperCase();
            const existente = lista.find((i) => String(i.id) === li.dataset.id && String(i.tamanho || "UNICO").toUpperCase() === tamanho && !i.material);
            const estoque = Number(li.dataset.estoque);
            if (existente) existente.quantidade = Math.min(Number(existente.quantidade) + q, estoque, 50);
            else lista.push({ id: li.dataset.id, nome: li.dataset.nome, preco: Number(li.dataset.preco), tamanho: tamanho,
                material: "", imagem: li.dataset.imagem || "", quantidade: q, estoque: estoque });
        });
        try { localStorage.setItem(CHAVE, JSON.stringify(lista)); } catch { return; }
        window.dispatchEvent(new CustomEvent("carrinho:recarregar"));
        window.dispatchEvent(new CustomEvent("carrinho:alterado"));
        document.getElementById("btnAbrirCarrinho")?.click();
        itens.forEach((li) => { const i = li.querySelector(".kit-input"); if (i) i.value = 0; });
        atualizar();
    });

    atualizar();
})();
