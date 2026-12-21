# Quadro de tarefas — Caveira 3D

Fonte inicial de coordenação entre as IAs (ver [COORDENACAO-IAS.md](COORDENACAO-IAS.md)).
Quem pega uma tarefa atualiza a linha dela **no mesmo PR** em que entrega o trabalho.
Status seguem a legenda do `AGENTS.md`: ⬜ não iniciado · 🟡 implementado, validação
pendente · 🟢 concluído e validado · 🔴 bloqueado · ♻️ reaberto.

## Pilha atual e ordem de merge

Em 2026-12-21 a pilha inteira (#7, #8, Etapa C, Etapa B, #11 e #12) entrou na `master` pelo PR #13, com CI verde.
O Thiago autorizou o Claude a mergear o que julgar necessário, inclusive PRs de outras IAs (ver COORDENACAO-IAS.md).

1. **Etapa D** — Muse: detalhes do vídeo (`feat/detalhes-video`) — agora nasce da `master`

## Tarefas

| Tarefa | Responsável | Branch / PR | Status | Próximo passo |
| --- | --- | --- | --- | --- |
| Logo/wordmark menor na barra | Grok | `feat/logo-wordmark-espacamento` · PR #7 | 🟡 aguardando merge | Thiago revisar e mergear (1º da pilha) |
| Quebra do CSS por página | Muse | `feat/css-por-pagina` · PR #8 | 🟡 aguardando CI/revisão | Merge depois do #7, trocando a base para `master` |
| Sistema de coordenação das IAs | Muse | `feat/coordenacao-ias` | 🟡 em andamento | Abrir PR empilhado sobre o #8 |
| Fase 1: correções rápidas + WhatsApp corrigido + slogan | Muse | `feat/fase1-correcoes-rapidas-v2` | 🟡 em andamento | PR empilhado sobre a Etapa C |
| Detalhes do vídeo (navbar, scrollbar, animações, footer…) | Muse | `feat/detalhes-video` · PR #17 | 🟢 na master (CI verde, merge pelo Claude) | — |
| Recorte do texto da logo (miolo das letras, serrilhado, letra preta no tema claro) | Claude | `feat/claude-logo-texto-recorte` · PR #11 | 🟢 na master (PR #13) | Merge depois da pilha atual (base `feat/coordenacao-ias`) |
| Fundo preto abaixo do rodapé no celular | Claude | `feat/claude-rodape-mobile` · PR #12 | 🟢 na master (PR #13) | Merge depois da pilha atual |
| Fase 2: fotos reais e página do produto completa (Pix, frete por CEP, especificações) | Claude (recorte inicial) | `feat/claude-produto-pix-garantia` · PR #14 | 🟢 garantia + informações abertas (na master); 🔴 Pix sem desconto definido | Sugestão: **Claude** — tarefa delimitada, mexe em template/serviço/testes; briefing pronto abaixo |
| Orçamento: arquivo acima de 10 MB volta com aviso | Claude | `feat/claude-orcamento-arquivo-grande` · PR #15 | 🟢 na master | — |
| UX/UI premium — auditoria + home | Claude | `feat/claude-ux-premium-home` | 🟡 aguardando CI/revisão | Próximo PR: página do produto |
| Fase 3: navegação e catálogo (filtros, ordenação, header consistente) | não atribuída | — | ⬜ | Sugestão: **Grok** — já mexeu no topo/logo, conhece a barra; ou ChatGPT para a parte de filtros |
| Fase 4: orçamento em destaque e conteúdo de apoio (guias, comparativos) | Claude (orçamento em destaque) | `feat/claude-orcamento-destaque` · PR #20 | 🟢 destaque do orçamento (na master); 🟡 guia de filamentos (`feat/claude-guia-filamentos`) | Sugestão: **ChatGPT** — texto/conteúdo e página de orçamento |
| Fase 5: infra e polimento (domínio próprio, velocidade, SEO, teste mobile) | Claude (robots/sitemap) | `feat/claude-seo-basico` · PR #21 | 🟢 robots + sitemap (na master); ⬜ domínio, velocidade | Sugestão: **Muse** — envolve deploy/Render e conferência geral; domínio depende de decisão/compra do Thiago |
| UX/UI premium: guia + auditoria da home e da página do produto | Claude (guia do Muse) | guia: `feat/muse-ux-ui-premium` · auditoria: branch a criar | 🟡 guia em PR; auditoria ⬜ | Thiago colar o prompt do PR do guia no Claude; briefing pronto abaixo |
| Ajuste das fotos reais no banco existente (UPDATE .png→.jpg no data.sql) | Muse | `feat/muse-ajuste-fotos-v2` | 🟡 aguardando CI/revisão | Mergear para as fotos do PR #34 não quebrarem nos produtos já cadastrados no Render |

| Regressão dos metadados SEO/Open Graph da home | ChatGPT | `feat/chatgpt-seo-meta-regression-tests` | 🟡 implementado, validação pendente | Aguardar CI e revisar resultado do teste `SeoMetadataTests` |

Atribuição das fases 2–5 é só sugestão: quem decide é o Thiago.

## Briefing pronto para o Claude (Fase 2, recorte inicial)

Copiar e colar para o Claude quando o Thiago decidir. Recorte pequeno de propósito:
preço no Pix e valor das parcelas já existem parcialmente; o foco aqui é a página do
produto decidir a compra sem chamar no WhatsApp.

```markdown
# Tarefa: página do produto — preço no Pix, garantia e especificações abertas

## Objetivo
Na página do produto (detalhes.html), mostrar o preço no Pix com desconto (se o
desconto estiver configurado), a garantia/assistência quando cadastrada e as
especificações técnicas já abertas, sem precisar expandir seção recolhida.

## Contexto
Loja Caveira 3D (Spring Boot + Thymeleaf). O CSS agora é quebrado por página:
estilo novo da página do produto vai em static/css/paginas/detalhes.css.
PRs empilhados em andamento (logo do Grok, CSS por página, coordenação, Fase 1):
sua branch nasce de master depois que eles mergearem, ou empilhada sobre a última
branch da pilha se ainda não tiverem mergeado — confirme com o Thiago antes.

## Antes de começar
- Leia o AGENTS.md inteiro e o docs/COORDENACAO-IAS.md.
- Branch: feat/claude-produto-pix-garantia. Não faça merge de nada.

## Arquivos prováveis
- src/main/resources/templates/detalhes.html
- src/main/resources/static/css/paginas/detalhes.css
- src/main/java/caveira/model/Produto.java (só leitura, salvo necessidade real)
- testes em src/test/java/caveira/ (criar/ampliar o que cobrir a exibição)

## Regras
- Sem <style>, sem style=, sem @import; aumentar o v= em fragments/css.html se mexer em CSS.
- Não inventar desconto, garantia ou especificação: só mostrar o que estiver
  cadastrado/configurado; sem dado, o bloco some.
- Fotos reais dos produtos estão fora deste recorte (dependem da loja).

## Critérios de aceite
- [ ] Preço no Pix visível na página do produto quando houver desconto configurado
- [ ] Garantia/assistência visível quando cadastrada, ausente quando não
- [ ] Especificações técnicas abertas por padrão
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] Testes pertinentes passando, com resultado registrado no PR

## O que NÃO fazer
- Não mexer em checkout, carrinho, cálculo de frete ou nas branches de outras IAs.
- Não alterar preços/descontos padrão da loja.

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

## Briefing pronto para o Claude (UX/UI premium — auditoria inicial)

Copiar e colar para o Claude depois que o PR do guia (`feat/muse-ux-ui-premium`)
entrar na `master`. Primeira aplicação do `docs/UX-UI-PREMIUM.md`: auditar antes
de redesenhar, uma tela por PR.

```markdown
# Tarefa: auditoria UX/UI premium da home e da página do produto

## Objetivo
Auditar a home (berzerk.html) e a página do produto (detalhes.html) contra o
docs/UX-UI-PREMIUM.md e entregar a primeira tela corrigida em PR, com prints
antes/depois em 390px e 1440px, claro e escuro.

## Contexto
Loja Caveira 3D (Spring Boot + Thymeleaf). O Thiago pediu um "modelo premium":
hierarquia, respiro, alinhamento, consistência e contenção — não mais efeitos.
O guia docs/UX-UI-PREMIUM.md traz os tokens e componentes atuais e o checklist
de revisão. A lição dos PRs #24/#27 vale aqui: regra compartilhada mora no
base/comum, nunca só no CSS da página.

## Antes de começar
- Leia o AGENTS.md inteiro, o docs/COORDENACAO-IAS.md e o docs/UX-UI-PREMIUM.md.
- Branch: feat/claude-ux-premium-home, a partir da master atual.
- Não toque em branches/PRs de outras IAs. Merge segue a regra de coordenação vigente.

## Arquivos prováveis
- src/main/resources/templates/berzerk.html e static/css/paginas/home.css (home)
- src/main/resources/templates/detalhes.html e static/css/paginas/detalhes.css (produto)
- static/css/base.css (só componente compartilhado: cards, botões, barra, rodapé)
- static/css/ajustes-globais.css (só responsivo/tema/motion que precisa vencer a página)

## Regras
- Auditoria primeiro: liste no PR o que fere o guia em cada tela, com print do antes.
- Uma tela por PR: comece pela home; a página do produto é o PR seguinte.
- Só tokens e componentes existentes; token novo precisa de justificativa no PR.
- Sem <style>, sem style=, sem @import; aumentar o v= em fragments/css.html se mexer em CSS.
- Alvos de toque ≥ 44px, foco visível, contraste AA, prefers-reduced-motion respeitado.
- Não inventar preço, desconto, garantia, avaliação ou foto.

## Critérios de aceite
- [ ] Auditoria das duas telas registrada no PR (o que fere o guia, por tela)
- [ ] Home corrigida conforme o checklist do docs/UX-UI-PREMIUM.md, colado no PR
- [ ] Prints antes/depois 390px e 1440px, claro e escuro, sem rolagem horizontal
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] CssPorPaginaTests e testes pertinentes passando, com resultado registrado

## O que NÃO fazer
- Não redesenhar o site inteiro, trocar paleta/fonte ou mexer em checkout/preços.
- Não mover regra compartilhada para o CSS de uma página.
- Não adicionar selo, pop-up ou animação que compita com produto e preço.

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```
