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
| Fase 3: navegação e catálogo (filtros, ordenação, header consistente) | não atribuída | — | ⬜ | Sugestão: **Grok** — já mexeu no topo/logo, conhece a barra; ou ChatGPT para a parte de filtros |
| Fase 4: orçamento em destaque e conteúdo de apoio (guias, comparativos) | Claude (orçamento em destaque) | `feat/claude-orcamento-destaque` · PR #20 | 🟢 destaque do orçamento (na master); 🟡 guia de filamentos (`feat/claude-guia-filamentos`) | Sugestão: **ChatGPT** — texto/conteúdo e página de orçamento |
| Fase 5: infra e polimento (domínio próprio, velocidade, SEO, teste mobile) | Claude (robots/sitemap) | `feat/claude-seo-basico` · PR #21 | 🟢 robots + sitemap (na master); ⬜ domínio, velocidade | Sugestão: **Muse** — envolve deploy/Render e conferência geral; domínio depende de decisão/compra do Thiago |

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
