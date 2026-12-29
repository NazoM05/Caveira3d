# Quadro de tarefas — Caveira 3D

Fonte inicial de coordenação entre as IAs (ver [COORDENACAO-IAS.md](COORDENACAO-IAS.md)).
Quem pega uma tarefa atualiza a linha dela **no mesmo PR** em que entrega o trabalho.
Status seguem a legenda do `AGENTS.md`: ⬜ não iniciado · 🟡 implementado, validação
pendente · 🟢 concluído e validado · 🔴 bloqueado · ♻️ reaberto.

## Pilha atual e ordem de merge

Em 2026-12-21 a pilha inteira (#7, #8, Etapa C, Etapa B, #11 e #12) entrou na `master` pelo PR #13, com CI verde.
O Thiago autorizou o Claude a mergear o que julgar necessário, inclusive PRs de outras IAs (ver COORDENACAO-IAS.md).

1. **Etapa D** — Muse: detalhes do vídeo (`feat/detalhes-video`) — agora nasce da `master`

Ordem de merge em 2026-12-21 (fim da manhã): não havia PR aberto quando a branch
`feat/claude-visita-video-esquerda-botafogo` nasceu da `master` (`20b0c6a`, depois dos PRs #60–#63). Ela é o único
PR aberto da rodada e pode entrar direto; o próximo PR que mexer em `berzerk.html`/`home.css` ou na seção
"Venha nos visitar" deve nascer dela (ou da `master` depois do merge).

## Tarefas

| Tarefa | Responsável | Branch / PR | Status | Próximo passo |
| --- | --- | --- | --- | --- |
| Ideias Originkit/Profitize na home (sem mexer na visita) | Muse | `feat/muse-ideias-home` | 🟡 implementado, validação pendente | CI verde + OK do Thiago para mergear |
| Logo/wordmark menor na barra | Grok | `feat/logo-wordmark-espacamento` · PR #7 | 🟡 aguardando merge | Thiago revisar e mergear (1º da pilha) |
| Quebra do CSS por página | Muse | `feat/css-por-pagina` · PR #8 | 🟡 aguardando CI/revisão | Merge depois do #7, trocando a base para `master` |
| Sistema de coordenação das IAs | Muse | `feat/coordenacao-ias` | 🟡 em andamento | Abrir PR empilhado sobre o #8 |
| Fase 1: correções rápidas + WhatsApp corrigido + slogan | Muse | `feat/fase1-correcoes-rapidas-v2` | 🟡 em andamento | PR empilhado sobre a Etapa C |
| Detalhes do vídeo (navbar, scrollbar, animações, footer…) | Muse | `feat/detalhes-video` · PR #17 | 🟢 na master (CI verde, merge pelo Claude) | — |
| Recorte do texto da logo (miolo das letras, serrilhado, letra preta no tema claro) | Claude | `feat/claude-logo-texto-recorte` · PR #11 | 🟢 na master (PR #13) | Merge depois da pilha atual (base `feat/coordenacao-ias`) |
| Fundo preto abaixo do rodapé no celular | Claude | `feat/claude-rodape-mobile` · PR #12 | 🟢 na master (PR #13) | Merge depois da pilha atual |
| Fase 2: confiança e página de produto (restante) | ver seção "Fase 2 — o que resta" abaixo | — | 🟡 parcial: fotos reais, garantia, informações abertas, ficha da peça impressa e avaliações na master; faltam frete por CEP, specs de impressora/filamento, condição de seminovo, estoque exibido e Pix | Briefings prontos abaixo, um por tarefa |
| Orçamento: arquivo acima de 10 MB volta com aviso | Claude | `feat/claude-orcamento-arquivo-grande` · PR #15 | 🟢 na master | — |
| UX/UI premium — auditoria + home | Claude | `feat/claude-ux-premium-home` · PR #35 | 🟢 na master | Próximo PR: página do produto (tarefa 2 da Fase 2 abaixo) |
| Fase 3: navegação e catálogo (filtros, ordenação, header consistente) | não atribuída | — | ⬜ | Sugestão: **Grok** — já mexeu no topo/logo, conhece a barra; ou ChatGPT para a parte de filtros |
| Fase 4: orçamento em destaque e conteúdo de apoio (guias, comparativos) | Claude (orçamento em destaque) | `feat/claude-orcamento-destaque` · PR #20 | 🟢 destaque do orçamento (na master); 🟡 guia de filamentos (`feat/claude-guia-filamentos`) | Sugestão: **ChatGPT** — texto/conteúdo e página de orçamento |
| Fase 5: infra e polimento (domínio próprio, velocidade, SEO, teste mobile) | Claude (robots/sitemap) | `feat/claude-seo-basico` · PR #21 | 🟢 robots + sitemap (na master); ⬜ domínio, velocidade | Sugestão: **Muse** — envolve deploy/Render e conferência geral; domínio depende de decisão/compra do Thiago |
| UX/UI premium: guia + auditoria da home e da página do produto | Claude (guia do Muse) | guia: PR #33 · home: PR #35 | 🟢 guia e home na master; ⬜ página do produto | Briefing da página do produto na tarefa 2 da Fase 2 abaixo |
| Regra de proporção em botões ("bonito é conta") + auditoria dos botões | Muse | `feat/muse-regra-proporcao-botoes` | 🟡 aguardando CI/revisão | Thiago revisar prints e mergear; regra nova vale para todo botão/pílula daqui em diante (ver `docs/UX-UI-PREMIUM.md`) |
| Ajuste das fotos reais no banco existente (UPDATE .png→.jpg no data.sql) | Muse | `feat/muse-ajuste-fotos-v2` · PR #44 | 🟢 na master; fotos confirmadas no ar | — |
| Regressão dos metadados SEO/Open Graph da home | ChatGPT | `feat/chatgpt-seo-meta-regression-tests` · PR #26 | 🟢 na master (CI verde) | — |
| Briefing da Fase 2 (restante) | Muse | `feat/muse-briefing-fase2` | 🟡 aguardando revisão/merge | Thiago revisar, mergear e repassar os prompts abaixo |
| Botões de ação azuis (desconto continua vermelho) | Muse | `feat/muse-botoes-azuis` | 🟢 na master (PR #49) | — |
| Selo de desconto vermelho também nos cards (outlet/home/catálogo/busca) | Muse | `feat/muse-selo-desconto-vermelho-v3` | 🟡 implementado, validação pendente | Thiago revisar CI e mergear; decisão dele em 2026-12-21 |
| **Pré-lançamento: tirar todo conteúdo genérico/de protótipo** | Thiago + cliente (dados reais) | `feat/muse-checklist-pre-lancamento` | 🔴 **bloqueante antes de subir o site final** | Cumprir [CHECKLIST-PRE-LANCAMENTO.md](CHECKLIST-PRE-LANCAMENTO.md) item a item; site atual é protótipo/apresentação, conteúdo de exemplo (ex.: seminovo/outlet do PR #51) só pode ficar até lá |
| Visual Versão G (branco + azul vivo #2B5CFF + acento ciano, decisão do Thiago) | Muse | `feat/muse-visual-versao-g` | 🟡 implementado, validação pendente | Thiago aprovou merge após #64 (mergeado) e fechamento do #65; registros/`v=` combinados |
| Visual Versão G **fiel à prévia** (hero gigante, faixa microtexto, títulos enormes, citação, seção final colorida) | Muse | `feat/muse-visual-versao-g-fiel` | 🟡 implementado, validação pendente | Thiago reclamou que o #66 só trocou tokens; revisar prints/CI e mergear |
| Vídeo do ambiente em "Venha nos visitar" (vídeo do @whelixd editado pelo Muse, provisório) | Claude (edição: Muse) | `feat/claude-video-ambiente-visita` | 🟢 na master (PR #61) | Autorização do @whelixd e vídeo próprio no checklist de pré-lançamento |
| "Venha nos visitar": vídeo na extrema esquerda, texto ao lado (PC e celular) + rua "Botafogo" | Claude | `feat/claude-visita-video-esquerda-botafogo` | 🟡 implementado, validação pendente | Thiago revisar CI/prints e mergear (sem conflito com PR aberto) |
| Hero glass da home sem banners (imagem "SUAS IDEIAS EM 3D" + barra glass, prévia aprovada) | Muse | `feat/muse-hero-glass` | 🟡 implementado, validação pendente | Thiago revisar CI/prints e mergear; campanhas seguem no admin/coleções, só o carrossel saiu da home; direito de uso da imagem no checklist de pré-lançamento |

Atribuição das fases 2–5 é só sugestão: quem decide é o Thiago.

## Fase 2 — o que resta (briefing de 2026-12-21, Muse)

Critério de pronto da fase (plano de melhorias): o cliente decide a compra de uma
impressora sem chamar no WhatsApp para perguntar preço no Pix, frete, garantia ou
especificações básicas.

### Já entregue (não refazer)

- **Fotos reais** de todos os produtos (PRs #34, #37, #38) + ajuste no banco
  existente (PR #44, fotos confirmadas no ar). A galeria da página do produto já
  suporta frente/costas/modelo/guia de tamanhos; foto de outro ângulo é cadastro,
  não código.
- **Cards** com foto mandando (`.produto-media` 4/5) e auditoria UX premium da
  home (PR #35).
- **Garantia/assistência** por produto: campo no cadastro, exibido só quando
  preenchido (PR #14). Preencher o cadastro de cada impressora depende de dado
  do Thiago — não é tarefa de código.
- **Informações abertas** ("O que você precisa saber" vem aberto, PR #14) e
  **ficha técnica da peça impressa** (medidas, peso, tempo, camada, preenchimento).
- **Avaliações** de quem comprou e recebeu, com moderação, na página do produto;
  convite "Avalie-nos no Google" na seção da loja física (PR #36).
- **Outlet** com preço antigo, desconto e % OFF exibidos; **estoque** com
  disponibilidade, "últimas unidades" no seletor e avise-me quando esgota.

### Tarefas restantes, em ordem sugerida (uma por PR)

| # | Tarefa | IA sugerida | Branch | Depende de |
| --- | --- | --- | --- | --- |
| 1 | Frete por CEP na página do produto — 🟢 PR #47 | Claude | `feat/claude-frete-cep-produto` | — |
| 2 | UX/UI premium da página do produto — 🟢 PR #50 | Claude | `feat/claude-ux-premium-produto` | depois da 1 (mesma tela) |
| 3 | Especificações técnicas de impressora/filamento abertas — 🟢 PR #59 | Claude (reatribuída do Grok em 2026-12-21: Grok sem tokens) | `feat/claude-specs-produto` | dados das specs no cadastro (Thiago) |
| 4 | Condição de seminovo/outlet explicada na página | ChatGPT | `feat/chatgpt-condicao-seminovo` · PR #51 | textos genéricos de protótipo aprovados pelo Thiago para apresentação; trocar pelos reais antes do lançamento (checklist de pré-lançamento) |
| 5 | Estoque real exibido ("últimas X", pronta entrega) — 🟢 PR #58 | Muse (assumiu a pedido do Thiago em 2026-12-21; era do ChatGPT, reatribuída do Grok sem tokens) | `feat/muse-estoque-exibido` | estoque real cadastrado (Thiago); retirada na loja só com confirmação dele |
| 6 | Preço no Pix com desconto de 5% (página, cards e checkout iguais) | Claude | `feat/claude-preco-pix` | 🟡 implementado em 2026-12-21 (PR aberto, aguardando CI e revisão): 5% configurável em Configurações › Textos › Desconto no Pix |
| 7 | Prova social: fotos de trabalhos entregues | ChatGPT | `feat/chatgpt-prova-social` | 🔴 fotos e autorização dos clientes (Thiago) |

Regras comuns a todas: ler `AGENTS.md`, `docs/COORDENACAO-IAS.md` e, em mudança
visual, `docs/UX-UI-PREMIUM.md`; CSS por página (regra compartilhada no
base/comum, lição dos PRs #24/#27); sem `<style>`, sem `style=`, sem `@import`;
aumentar o `v=` em `fragments/css.html` ao mexer em CSS; não inventar preço,
desconto, garantia, estoque ou avaliação — sem dado cadastrado, o bloco some;
atualizar `AGENTS.md` e este quadro no mesmo PR; relatório no template da
coordenação.

**Reatribuição 2026-12-21:** o Grok ficou sem tokens e o Thiago dividiu as
tarefas dele: a 3 (especificações) vai para o Claude e a 5 (estoque) para o
ChatGPT. Sequência sugerida: o Claude termina a 6 (Pix 5%, já em andamento)
e depois pega a 3; o ChatGPT termina a 4 (seminovo/outlet), faz a prova
social genérica de protótipo e depois pega a 5. Como specs (3), estoque (5)
e seminovo (4) mexem na página do produto (`detalhes.html`/`detalhes.css`),
só uma dessas tarefas por vez nessa tela: a próxima só começa depois do
merge da anterior, para não conflitar. A ordem da rodada (tabela) não muda.

**Atualização 2026-12-21:** a pedido do Thiago, o Muse assumiu a tarefa 5
(estoque exibido, `feat/muse-estoque-exibido`) no lugar do ChatGPT. Ela sobrepõe
`detalhes.html`, `AGENTS.md` e este quadro com o PR #51 (seminovo/outlet, em
aberto): mergear um, depois o outro resolvendo os registros — sem conflito de
conteúdo esperado no bloco de estoque.

Merge é do Thiago (exceção vigente do Claude registrada na coordenação), na
ordem da tabela quando duas tarefas mexem na mesma tela.

### Prompt pronto — tarefa 1 (Claude): frete por CEP na página do produto

```markdown
# Tarefa: cálculo de frete por CEP na página do produto

## Objetivo
Na página do produto (detalhes.html), o visitante digita o CEP e vê as opções de
entrega e o valor do frete daquele produto (quantidade selecionada), sem precisar
logar nem ir ao checkout. Estimativa honesta: o valor que vale é o recalculado ao
confirmar o pedido, e isso fica escrito na tela.

## Contexto
Fase 2 do plano de melhorias (confiança). Já existe cotação no checkout:
FreteController GET /frete/cotar (CEP, UF, itens do carrinho) via PedidoService,
com regras de frete grátis e Melhor Envio. A página do produto hoje só mostra a
faixa genérica de vantagens ("Frete grátis / Regiões selecionadas").

## Antes de começar
- Leia o AGENTS.md inteiro, docs/COORDENACAO-IAS.md e docs/UX-UI-PREMIUM.md.
- Branch: feat/claude-frete-cep-produto, a partir da master atual.

## Arquivos prováveis
- src/main/resources/templates/detalhes.html e static/css/paginas/detalhes.css
- src/main/java/caveira/controller/FreteController.java (endpoint público de
  estimativa para 1 produto, reaproveitando PedidoService — sem duplicar regra)
- configuração de segurança (liberar só esse endpoint de estimativa, se preciso)
- testes em src/test/java/caveira/

## Regras
- Reaproveitar a regra de frete existente; nenhum valor de frete hardcoded novo.
- CEP inválido/incompleto mostra erro humano e preserva o que foi digitado.
- Sem login, sem gravar nada, sem expor dado de outro cliente.
- Visual pelo guia premium: um campo + botão, toque ≥ 44px, foco visível,
  resultado sem pular o layout, 390px e 1440px, claro e escuro.

## Critérios de aceite
- [ ] CEP válido mostra opções/prazos/valores iguais aos do checkout para o mesmo item
- [ ] Frete grátis aparece quando a regra atual concede, com o motivo
- [ ] CEP inválido não quebra a página nem some com o produto
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] Testes pertinentes passando, com resultado registrado no PR

## O que NÃO fazer
- Não mexer no cálculo/regras de frete, checkout ou carrinho além do necessário.
- Não prometer prazo que a cotação não devolve.

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

### Prompt pronto — tarefa 2 (Claude): UX/UI premium da página do produto

```markdown
# Tarefa: auditoria UX/UI premium da página do produto

## Objetivo
Auditar detalhes.html contra docs/UX-UI-PREMIUM.md e entregar a tela corrigida
em um PR, com prints antes/depois em 390px e 1440px, claro e escuro. É a segunda
tela da auditoria iniciada na home (PR #35).

## Contexto
Modelo premium do Thiago: hierarquia, respiro, alinhamento, consistência e
contenção. A página já tem foto real, preço/parcelas, garantia quando cadastrada,
ficha da peça impressa, avaliações e (tarefa 1 da Fase 2) frete por CEP — esta
tarefa é apresentação, não funcionalidade nova.

## Antes de começar
- Leia o AGENTS.md inteiro, docs/COORDENACAO-IAS.md e docs/UX-UI-PREMIUM.md.
- Branch: feat/claude-ux-premium-produto, a partir da master atual (depois do
  merge da tarefa 1, ou empilhada nela combinando antes).

## Arquivos prováveis
- src/main/resources/templates/detalhes.html e static/css/paginas/detalhes.css
- static/css/base.css só para componente compartilhado

## Regras
- Auditoria primeiro: listar no PR o que fere o guia, com print do antes.
- Só tokens/componentes existentes; token novo exige justificativa no PR.
- Toque ≥ 44px (conferir .btn-favorito), foco visível, contraste AA,
  prefers-reduced-motion, sem rolagem horizontal.
- Checklist de revisão do guia colado no PR, item a item.

## Critérios de aceite
- [ ] Auditoria registrada e tela corrigida conforme o checklist do guia
- [ ] Prints antes/depois 390px e 1440px, claro e escuro
- [ ] Nada de preço, desconto, garantia ou avaliação inventados
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] CssPorPaginaTests e testes pertinentes passando

## O que NÃO fazer
- Não redesenhar o site, trocar paleta/fonte nem mexer em checkout/preços.
- Não mover regra compartilhada para o CSS da página (lição #24/#27).

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

### Prompt pronto — tarefa 3 (Claude): especificações técnicas abertas

```markdown
# Tarefa: especificações técnicas de impressora e filamento na página do produto

## Objetivo
Impressora e filamento mostram especificações técnicas estruturadas e abertas na
página do produto (ex.: área de impressão, velocidade, temperatura, diâmetro,
peso), como a peça impressa já mostra a ficha técnica. Só aparece o que estiver
cadastrado; sem cadastro, nada muda na página.

## Contexto
Fase 2. Hoje a ficha técnica (detalhes.html, .detalhes-ficha) cobre só a peça
impressa; especificação de impressora vive em texto livre na descrição do
cadastro (data.sql). Os dados reais das specs são do Thiago/loja: a tarefa cria
o campo e a exibição, não inventa especificação.

## Antes de começar
- Leia o AGENTS.md inteiro, docs/COORDENACAO-IAS.md e docs/UX-UI-PREMIUM.md.
- Branch: feat/claude-specs-produto, a partir da master atual.

## Arquivos prováveis
- src/main/java/caveira/model/Produto.java e migração Flyway nova (seguir o
  padrão das migrações existentes; conferir a última versão antes de numerar)
- cadastro no admin (templates/admin e controller/serviço do produto)
- src/main/resources/templates/detalhes.html e static/css/paginas/detalhes.css
- testes em src/test/java/caveira/

## Regras
- Campo opcional e aparado, no padrão do campo garantia (PR #14).
- Exibição aberta, sem acordeão fechado; lista definição/valor legível no celular.
- Não preencher spec de nenhum produto sem fonte confirmada pelo Thiago.

## Critérios de aceite
- [ ] Admin cadastra/edita as especificações; página exibe só as preenchidas
- [ ] Produto sem specs continua igual ao atual
- [ ] Migração idempotente no padrão do projeto, testada
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] Testes pertinentes passando, com resultado registrado no PR

## O que NÃO fazer
- Não inventar especificação, não mexer em preço/estoque/checkout.

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

### Prompt pronto — tarefa 4 (ChatGPT): condição de seminovo/outlet

```markdown
# Tarefa: explicar a condição de seminovo e outlet na página do produto

## Objetivo
Produto seminovo ou de outlet mostra um bloco claro de condição na página:
o que significa, o que foi revisado e qual garantia vale — só com texto que o
Thiago confirmar. Sem confirmação, entregue a estrutura com o texto marcado
como pendente no PR, sem publicar promessa inventada.

## Contexto
Fase 2 (confiança). Hoje seminova é só o nome/descrição do cadastro ("Seminova
revisada na oficina...") e outlet é preço antigo + % OFF. Não há bloco
padronizado de condição nem garantia de seminovo publicada.

## Antes de começar
- Leia o AGENTS.md inteiro, docs/COORDENACAO-IAS.md e docs/UX-UI-PREMIUM.md.
- Branch: feat/chatgpt-condicao-seminovo, a partir da master atual.
- Pergunte ao Thiago (via relatório/PR) o texto de garantia de seminovo antes
  de fechar; não invente prazo nem cobertura.

## Arquivos prováveis
- src/main/resources/templates/detalhes.html e static/css/paginas/detalhes.css
- campo/texto editável no padrão das configurações de texto existentes, se couber
- testes em src/test/java/caveira/

## Regras
- Bloco só aparece em produto seminovo/outlet; produto novo não muda.
- Linguagem direta, sem selo chamativo competindo com preço e foto (guia premium).

## Critérios de aceite
- [ ] Thiago aprovar os textos de condição, revisões e garantia antes de preencher os campos em Configurações
- [ ] CI/testes pertinentes verdes; só então validar a entrega
- [ ] Produto novo sem bloco; nenhum texto de garantia inventado
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] Testes pertinentes passando, com resultado registrado no PR

## O que NÃO fazer
- Não alterar preço/desconto de outlet nem cadastro de produtos.

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

### Prompt pronto — tarefa 5 (ChatGPT): estoque real exibido

```markdown
# Tarefa: exibir estoque real e pronta entrega na página do produto

## Objetivo
Quando houver estoque cadastrado, a página do produto mostra a situação real:
"últimas X unidades" no estoque baixo e pronta entrega/retirada na loja quando
for verdade. Sem estoque cadastrado, mantém o comportamento atual — nunca
inventar quantidade nem prazo.

## Contexto
Fase 2. Produto já tem estoque por tamanho, situação OK/BAIXO/ESGOTADO e
avise-me; hoje a página mostra só "Estoque disponível" genérico e a quantidade
baixa aparece apenas no title do seletor de tamanho.

## Antes de começar
- Leia o AGENTS.md inteiro, docs/COORDENACAO-IAS.md e docs/UX-UI-PREMIUM.md.
- Branch: feat/chatgpt-estoque-exibido, a partir da master atual.

## Arquivos prováveis
- src/main/resources/templates/detalhes.html e static/css/paginas/detalhes.css
- src/main/java/caveira/model/Produto.java (só leitura, salvo necessidade real)
- testes em src/test/java/caveira/

## Regras
- Quantidade exibida é a do cadastro, do tamanho selecionado; trocou o tamanho,
  atualiza o texto.
- Retirada na loja só se o Thiago confirmar que vale para o produto/categoria.
- Sem urgência falsa: nada de contador ou "só hoje" (guia premium).

## Critérios de aceite
- [ ] Estoque baixo mostra a quantidade real; esgotado mantém avise-me
- [ ] Sem estoque cadastrado, página igual à atual
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] Testes pertinentes passando, com resultado registrado no PR

## O que NÃO fazer
- Não mexer na baixa de estoque, carrinho ou checkout.

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

### Prompt pronto — tarefa 6 (Claude): preço no Pix com 5% de desconto

**Decisão do Thiago (2026-12-21): desconto de 5% no Pix, percentual configurável
no admin, "só pra testar"** — valor inicial de teste, para ajustar depois pelo
painel sem mexer em código. Tarefa destravada; repassar quando chegar a vez dela
na ordem da rodada (depois das tarefas 1–5, ou antes se o Thiago pedir).

```markdown
# Tarefa: preço no Pix com 5% de desconto, igual na página, nos cards e no checkout

## Objetivo
Mostrar o preço no Pix com 5% de desconto na página do produto e nos cards, e o
checkout cobrar exatamente esse valor quando o pagamento for Pix. O percentual é
configurável no admin (valor inicial: 5%, em caráter de teste — o Thiago quer
poder ajustar depois sem mexer em código); 0% desliga tudo e a loja volta ao
comportamento atual.

## Contexto
Fase 2 do plano de melhorias (confiança). Hoje a loja não tem desconto no Pix em
lugar nenhum, nem no checkout (PR #14) — mostrar preço de Pix sem o checkout
cobrar o mesmo valor seria propaganda enganosa. Decisão do Thiago em 2026-12-21:
5% de desconto no Pix, configurável no admin, só para testar. Exemplos com 5%:
produto de R$ 2.499,90 sai por R$ 2.374,91 no Pix; filamento de R$ 99,90 sai por
R$ 94,91.

## Antes de começar
- Leia o AGENTS.md inteiro, docs/COORDENACAO-IAS.md e docs/UX-UI-PREMIUM.md.
- Branch: feat/claude-preco-pix, a partir da master atual.

## Arquivos prováveis
- serviço de preço/pedido (cálculo no servidor, nunca só no navegador)
- configuração no painel, no padrão das configurações existentes da loja
  (ex.: faixas do kit de filamentos em Configurações), com padrão 5
- templates/detalhes.html, cards (fragments), carrinho e checkout
- testes em src/test/java/caveira/

## Regras
- Um único cálculo no servidor alimenta página, card, carrinho e cobrança: o
  mesmo percentual, aplicado uma única vez, sobre a mesma base. Sem desconto
  duplicado (nada de aplicar no item e de novo no total, nem somar com outro
  desconto de Pix escondido).
- Arredondamento consistente (centavos, mesmo critério em todos os lugares):
  o valor final exibido na página/card é idêntico, centavo a centavo, ao valor
  cobrado no checkout Pix para o mesmo item/quantidade.
- Percentual lido da configuração do admin; 0% (ou vazio) desliga sem resíduo
  visual nem de cálculo. Valor inválido no painel não quebra a loja.
- Interação com outlet, kit de filamentos e cupom definida e testada
  (acumula ou não acumula — registrar a decisão no PR). Frete não entra na
  base do desconto, salvo decisão registrada em contrário.
- Parcela continua sobre o preço de cartão, sem desconto de Pix.
- Visual pelo guia premium: preço no Pix legível junto do preço cheio e das
  parcelas, sem poluir o card; 390px e 1440px, claro e escuro.

## Critérios de aceite
- [ ] Preço no Pix igual na página, no card e no valor cobrado no checkout
- [ ] Percentual alterado no admin reflete em todos os lugares sem novo deploy
- [ ] 0% desliga sem resíduo visual nem de cálculo
- [ ] Sem desconto duplicado; outlet/kit/cupom com comportamento testado
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] Testes pertinentes passando, com resultado registrado no PR

## O que NÃO fazer
- Não mudar o percentual inicial de 5% por conta própria nem anunciar desconto
  que o checkout não cobre.
- Não aplicar o desconto só na exibição (navegador) sem o servidor cobrar igual.

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

### Tarefa 7 — prova social em protótipo (ChatGPT)

- Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (branch `feat/chatgpt-prova-social-prototipo`).
- A home recebe três cards demonstrativos com imagens de peças já presentes no catálogo.
- Título, introdução, títulos e descrições dos cards são editáveis em Admin > Configurações > Textos.
- Os cards e o aviso deixam explícito que imagens/textos são exemplos e não representam clientes, pedidos ou entregas reais.
- Antes do lançamento, substituir as imagens e textos por trabalhos reais e obter autorização dos clientes. Não publicar rostos, nomes ou depoimentos sem autorização.


- 2026-12-21 — Organização mobile da home + equilíbrio em telas largas (Muse, branch `feat/muse-mobile-organizado`): 🟡 validação pendente (CI e prints 390px/1920px claro/escuro).
- 2026-12-25 — Luz ondulando no painel do login/criar conta (Claude, branch `feat/claude-login-luz`): ✅ CI e prints 1440/390 ok.
- 2026-12-25 — Hero da home com a caveira em partículas (Claude, branch `feat/claude-hero-caveira`): ✅ CI e prints 1440/390 ok.
- 2026-12-25 — Caveira do hero reagindo ao mouse + luz do login mais desfocada (Claude, branch `feat/claude-hero-mouse-luz-suave`): ✅ CI ok; toque testado em emulação.
- 2026-12-25 — Caveira do hero só reage ao mouse, sem explosão automática (Claude, branch `feat/claude-hero-sem-explosao`): ✅ CI ok.
- 2026-12-25 — Título "Você também pode gostar" nas sugestões do produto (Claude, branch `feat/claude-titulo-sugestoes`): ✅ após CI.
- 2026-12-25 — Login/criar conta/esqueci/redefinir senha redistribuídos (Claude, branch `feat/claude-login-distribuicao`): ✅ CI e prints.
- 2026-12-25 — Otimização: webp das fotos e cache de CSS/JS (Claude, branch `feat/claude-otimiza-imagens`): ✅ após CI.
- 2026-12-26 — Timeline do orçamento na home + login ocupando a tela no celular (Claude, branch `feat/claude-timeline-orcamento-login`): ✅ após CI e prints.
- 2026-12-28 — 7 regras do reel @theecommguy na página de pedidos (Muse, branch `feat/muse-pedidos-um-botao-principal`): nome do produto como título, um botão principal contextual, trilha de progresso, status neutro com cor só em atenção, secundárias em "Mais ações"; regras registradas no guia UX/UI. Auditoria do site todo em andamento. 🟡 validação pendente (prints e OK do Thiago).
- 2026-12-28 — 10 regras de animação do reel @theecommguy (Muse, branch `feat/muse-animacoes-10-regras`, empilhada sobre a do PR #89): cascata 50ms nas grades/listas, dropdown nasce em .95 em 200ms, saída mais curta que entrada (toast/acordeão), modal em .95, squash nos switches, antecipação no clique principal, sem mola no menu; regras registradas no guia UX/UI. 🟡 validação pendente (prints e OK do Thiago; PR com base na branch do #89 ou rebase pra master após o merge dele).
