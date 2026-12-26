// Home: "Como funciona o orçamento" como timeline (pedido do Thiago, 2026-12-25). Cada bolinha abre o seu passo;
// as anteriores ficam marcadas e a linha em degradê avança até a aberta. Sem JS, a lista dos 5 passos aparece inteira.
(function () {
  var raiz = document.querySelector('[data-processo-tl]');
  if (!raiz) return;
  var bts = raiz.querySelectorAll('.tl-linha button'), itens = raiz.querySelectorAll('.processo-passos li');
  var barra = raiz.querySelector('.tl-progresso'), ant = raiz.querySelector('.tl-ant'), prox = raiz.querySelector('.tl-prox');
  var atual = 0;
  function abre(n, foco) {
    atual = n;
    for (var i = 0; i < bts.length; i++) {
      bts[i].setAttribute('aria-selected', i === n ? 'true' : 'false');
      bts[i].tabIndex = i === n ? 0 : -1;
      bts[i].classList.toggle('feito', i < n);
      itens[i].classList.toggle('ativo', i === n);
      itens[i].hidden = i !== n;
    }
    linha();
    ant.disabled = n === 0; prox.disabled = n === bts.length - 1;
    if (foco) bts[n].focus();
  }
  function linha() { barra.style.width = (bts[atual].offsetLeft - bts[0].offsetLeft) + 'px'; } // estado em tempo de execução
  raiz.classList.add('tl-ativa');
  bts.forEach(function (b, i) { b.addEventListener('click', function () { abre(i); }); });
  raiz.querySelector('.tl-linha').addEventListener('keydown', function (e) {
    if (e.key === 'ArrowRight' && atual < bts.length - 1) { e.preventDefault(); abre(atual + 1, true); }
    if (e.key === 'ArrowLeft' && atual > 0) { e.preventDefault(); abre(atual - 1, true); }
  });
  ant.addEventListener('click', function () { if (atual > 0) abre(atual - 1); });
  prox.addEventListener('click', function () { if (atual < bts.length - 1) abre(atual + 1); });
  window.addEventListener('resize', linha);
  abre(0);
})();
